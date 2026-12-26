package dev.hodos.harness.gate;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

// Each named branch is cherry-picked onto the checked-out branch in the order given: its
// decision records numbered, its worktree's git-ignored `local/` copied without overwriting, its
// worktree removed; a conflict aborts that pick and stops the merge. The compile runs last.
final class Merge {

  private static final String COMPILE = "compileJava compileTestJava -q";

  private final Context context;
  private final Git git;
  private final DecisionNumbers numbers;

  Merge(Context context) {
    this.context = context;
    this.git = new Git(context);
    this.numbers = new DecisionNumbers(context, git);
  }

  int run(List<String> branches) {
    for (String branch : branches) {
      if (git.run("rev-parse", "--verify", "--quiet", branch + "^{commit}").exit() != 0) {
        print("merge stopped: " + branch + " does not exist; 0 merged");
        return 1;
      }
    }
    int merged = 0;
    for (String branch : branches) {
      Outcome picked = pick(branch);
      if (picked.exit() != 0) {
        String paths = git.out("diff", "--name-only", "--diff-filter=U").replace('\n', ' ');
        git.run("cherry-pick", "--abort");
        String reason = paths.isEmpty() ? failure(picked) : "conflicts in " + paths;
        print("merge stopped: " + branch + " " + reason + "; " + merged + " merged");
        return 1;
      }
      if (!numbers.apply().isEmpty()) {
        git.run("commit", "--amend", "--no-edit", "-q");
      }
      settle(branch);
      merged++;
    }
    int compile = new Suites(context).run("Merge compile", context.repository(), List.of(COMPILE));
    print(
        "merged %d branches head=%s compile_exit=%d"
            .formatted(merged, git.out("rev-parse", "--short", "HEAD"), compile));
    return compile;
  }

  private Outcome pick(String branch) {
    List<String> commits =
        git.out(
                "rev-list",
                "--reverse",
                "--no-merges",
                "--cherry-pick",
                "--right-only",
                "HEAD..." + branch)
            .lines()
            .toList();
    if (commits.isEmpty()) {
      return new Outcome(0, "", "", false);
    }
    String[] command =
        Stream.concat(Stream.of("cherry-pick"), commits.stream()).toArray(String[]::new);
    return git.run(command);
  }

  private static String failure(Outcome picked) {
    String text = picked.error().isBlank() ? picked.output() : picked.error();
    return "fails: " + text.strip().lines().findFirst().orElse("no message from git");
  }

  private void settle(String branch) {
    for (Worktree tree : context.ports().repo().worktrees()) {
      if (tree.branch().equals(branch)) {
        copyLocal(tree.path().resolve("local"), context.repository().resolve("local"));
        new Worktrees(context).remove(tree.path());
      }
    }
  }

  private static void copyLocal(Path from, Path to) {
    if (!Files.isDirectory(from)) {
      return;
    }
    try (Stream<Path> paths = Files.walk(from)) {
      for (Path path : paths.toList()) {
        Path target = to.resolve(from.relativize(path).toString());
        if (Files.isDirectory(path)) {
          Files.createDirectories(target);
        } else if (!Files.exists(target)) {
          Files.copy(path, target, StandardCopyOption.COPY_ATTRIBUTES);
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot copy " + from, e);
    }
  }

  private void print(String line) {
    context.terminal().out().println(line);
    context.terminal().out().flush();
  }
}
