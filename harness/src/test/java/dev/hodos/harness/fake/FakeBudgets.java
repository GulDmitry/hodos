package dev.hodos.harness.fake;

import dev.hodos.harness.seam.Budget;
import dev.hodos.harness.seam.BudgetReading;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

// Each read answers the next exit in turn; the battery is never at its floor.
public final class FakeBudgets implements Budget {

  private final Deque<Integer> exits;

  public FakeBudgets(List<Integer> exits) {
    this.exits = new ArrayDeque<>(exits);
  }

  @Override
  public BudgetReading read() {
    return new BudgetReading("budget", exits.removeFirst());
  }

  @Override
  public BudgetReading battery() {
    return new BudgetReading("battery", 0);
  }
}
