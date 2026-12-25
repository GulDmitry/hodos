package dev.hodos.loop.budget;

import dev.hodos.loop.seam.Budget;
import dev.hodos.loop.seam.BudgetReading;
import dev.hodos.loop.verb.Context;

public final class WeeklyBudget implements Budget {

  private final Context context;

  public WeeklyBudget(Context context) {
    this.context = context;
  }

  @Override
  public BudgetReading read() {
    return new BudgetReading("budget: not built", context.terminal().notBuilt("budget"));
  }

  @Override
  public BudgetReading battery() {
    return new BudgetReading("battery: not built", context.terminal().notBuilt("battery"));
  }
}
