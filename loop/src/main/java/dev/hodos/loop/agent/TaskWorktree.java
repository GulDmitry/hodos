package dev.hodos.loop.agent;

import dev.hodos.loop.port.Program;
import dev.hodos.loop.verb.Context;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

// A task's worktree is the one on a branch `<task>-<slug>`, the task's key lower-cased.
final class TaskWorktree {

  private static final Duration LIMIT = Duration.ofSeconds(30);

  private final Context context;

  TaskWorktree(Context context) {
    this.context = context;
  }

  Optional<Path> of(String task) {
    String listing =
        context
            .ports()
            .programs()
            .run(
                new Program(
                    List.of("git", "worktree", "list", "--porcelain"),
                    context.repository(),
                    Map.of(),
                    "",
                    LIMIT))
            .output();
    String branch = "branch refs/heads/" + task.toLowerCase(Locale.ROOT) + "-";
    String worktree = "";
    for (String line : listing.lines().toList()) {
      if (line.startsWith("worktree ")) {
        worktree = line.substring("worktree ".length());
      } else if (line.startsWith(branch)) {
        return Optional.of(Path.of(worktree));
      }
    }
    return Optional.empty();
  }
}
