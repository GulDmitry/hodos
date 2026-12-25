package dev.hodos.harness.agent;

import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.verb.Context;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

// A task's worktree is the one on a branch `<task>-<slug>`, the task's key lower-cased.
final class TaskWorktree {

  private final Context context;

  TaskWorktree(Context context) {
    this.context = context;
  }

  Optional<Path> of(String task) {
    String branch = task.toLowerCase(Locale.ROOT) + "-";
    return context.ports().repo().worktrees().stream()
        .filter(tree -> tree.branch().startsWith(branch))
        .map(Worktree::path)
        .findFirst();
  }
}
