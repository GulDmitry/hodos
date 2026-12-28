package dev.hodos.harness.gate;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Repo;
import dev.hodos.harness.verb.Context;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

// Folds the `fixup!` commits past the base into their targets; the tree of HEAD must be the same
// after, else HEAD goes back to where it was.
final class Squash {

  private final Context context;
  private final Repo repo;
  private final Path folder;

  Squash(Context context) {
    this.context = context;
    repo = context.ports().repo();
    folder = context.repository();
  }

  int run(Optional<String> given) {
    Optional<String> base = given.or(this::upstream);
    if (base.isEmpty()) {
      context.terminal().err().println("hodos-loop --squash: no base given and no upstream");
      context.terminal().err().flush();
      return 2;
    }
    String head = out("rev-parse", "HEAD");
    String before = out("rev-parse", "HEAD^{tree}");
    int fixups = fixups(base.get());
    Outcome rebased =
        repo.git(
            folder,
            List.of(
                "-c",
                "sequence.editor=:",
                "rebase",
                "-i",
                "--autosquash",
                "--autostash",
                base.get()));
    if (rebased.exit() != 0) {
      repo.git(folder, List.of("rebase", "--abort"));
      print("squash stopped: rebase onto " + base.get() + " failed; head=" + short7(head));
      return 1;
    }
    String after = out("rev-parse", "HEAD^{tree}");
    if (!after.equals(before)) {
      repo.git(folder, List.of("reset", "--keep", head));
      print("squash stopped: tree changed " + short7(before) + " to " + short7(after) + "; reset");
      return 1;
    }
    print("squashed %d fixups tree=%s unchanged".formatted(fixups, short7(after)));
    return 0;
  }

  private Optional<String> upstream() {
    Outcome found =
        repo.git(
            folder, List.of("rev-parse", "--abbrev-ref", "--symbolic-full-name", "@{upstream}"));
    return found.exit() == 0 ? Optional.of(found.output().strip()) : Optional.empty();
  }

  private int fixups(String base) {
    return (int)
        out("log", "--format=%s", base + "..HEAD")
            .lines()
            .filter(subject -> subject.startsWith("fixup! "))
            .count();
  }

  private String out(String... arguments) {
    return repo.git(folder, List.of(arguments)).output().strip();
  }

  private static String short7(String hash) {
    return hash.substring(0, Math.min(7, hash.length()));
  }

  private void print(String line) {
    context.terminal().out().println(line);
    context.terminal().out().flush();
  }
}
