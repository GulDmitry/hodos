package dev.hodos.harness.gate;

import dev.hodos.harness.seam.Budget;
import dev.hodos.harness.seam.EndGate;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Terminal;
import java.nio.file.Path;

// The batch's end gate tests only what is committed: another task's uncommitted files in the
// checkout once turned it red.
public final class WorktreeEndGate implements EndGate {

  private static final int BATTERY_FLOOR = 4;

  private final Context context;
  private final Budget budget;
  private final Worktrees worktrees;
  private final Suites suites;

  public WorktreeEndGate(Context context, Budget budget) {
    this.context = context;
    this.budget = budget;
    worktrees = new Worktrees(context);
    suites = new Suites(context);
  }

  @Override
  public int run() {
    Terminal terminal = context.terminal();
    // commit-gated stays, so the next loop's end gate covers these commits.
    if (budget.battery().exit() == BATTERY_FLOOR) {
      terminal.err().println("hodos-loop: on battery at its floor; the end gate is deferred.");
      terminal.err().flush();
      return 0;
    }
    String head = context.ports().repo().head();
    if (context.state().read("start").filter(head::equals).isPresent()) {
      terminal.err().println("hodos-loop: nothing committed since the loop's start; no gate run.");
      terminal.err().flush();
      return 0;
    }
    Path tree = worktrees.folder().resolve("end-gate");
    worktrees.remove(tree);
    worktrees.prune();
    worktrees.add(tree, head);
    int exit;
    try {
      exit = suites.run("End gate", tree, context.config().endGateSuites());
    } finally {
      worktrees.remove(tree);
    }
    context.state().write("gated", head + "\n");
    return exit;
  }
}
