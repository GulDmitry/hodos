package dev.hodos.harness.session;

import dev.hodos.harness.board.Closure;
import java.util.List;

// The words of a refused end, each naming what to do next.
final class Refusals {

  private Refusals() {}

  static String running(List<String> busy) {
    return "refused, still running:\n"
        + String.join("\n", busy)
        + "\nWait for its notification, read its result, finish the job, then retry.";
  }

  static String doneOpen(Closure closure) {
    return "refused, a Done task stays open ("
        + String.join(",", closure.ids())
        + "):\n"
        + closure.failure().orElse("")
        + "\nClose it, then retry.";
  }

  static String leftovers(List<String> items) {
    return "refused, the loop would leave garbage:\n"
        + String.join("\n", items)
        + "\nLand or discard each, remove it, then retry.";
  }

  static String budgetLeft(int exit) {
    return "refused, the budget is not spent (budget exit "
        + exit
        + "). Keep working: the next backlog task, else a draft, else a refresh gate; on exit 3"
        + " hand off (--handoff); the owner's stop is --done --owner.";
  }
}
