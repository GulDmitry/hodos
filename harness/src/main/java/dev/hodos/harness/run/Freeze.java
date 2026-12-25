package dev.hodos.harness.run;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.verb.Context;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// At a refusal each dirty task worktree is committed as WIP, so the next loop resumes it, and every
// In Progress task notes where.
final class Freeze {

  private static final Duration LIMIT = Duration.ofSeconds(60);

  private final Context context;

  Freeze(Context context) {
    this.context = context;
  }

  void freeze(String refusal) {
    Path folder = context.repository().resolve(".claude").resolve("worktrees");
    List<String> branches = new ArrayList<>();
    for (Worktree tree : context.ports().repo().worktrees()) {
      if (tree.path().startsWith(folder) && committed(tree.path())) {
        branches.add(tree.branch().isEmpty() ? tree.path().toString() : tree.branch());
      }
    }
    String notes =
        "Hand-off (refusal). Frozen at a refusal: %s; WIP commits on %s"
            .formatted(refusal, branches.isEmpty() ? "none" : String.join(" ", branches));
    Pattern id = Pattern.compile(Pattern.quote(context.config().taskPrefix()) + "-\\d+");
    id.matcher(context.ports().board().tasks("In Progress"))
        .results()
        .map(MatchResult::group)
        .distinct()
        .forEach(task -> context.ports().board().note(task, notes));
  }

  // Explicit paths, never `add -A` (AGENTS.md "Git").
  private boolean committed(Path tree) {
    if (git(tree, List.of("status", "--porcelain")).output().isBlank()) {
      return false;
    }
    List<String> paths =
        Stream.of(
                git(tree, List.of("ls-files", "-z", "-m", "-o", "-d", "--exclude-standard"))
                    .output()
                    .split("\0"))
            .filter(path -> !path.isEmpty())
            .distinct()
            .toList();
    List<String> add = new ArrayList<>(List.of("add", "--all", "--"));
    add.addAll(paths);
    return git(tree, add).exit() == 0
        && git(tree, List.of("commit", "-q", "-m", "WIP: frozen at a refusal")).exit() == 0;
  }

  private Outcome git(Path tree, List<String> arguments) {
    List<String> command = new ArrayList<>(List.of("git"));
    command.addAll(arguments);
    return context.ports().programs().run(new Program(command, tree, Map.of(), "", LIMIT));
  }
}
