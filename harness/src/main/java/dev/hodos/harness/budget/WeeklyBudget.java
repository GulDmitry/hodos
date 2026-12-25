package dev.hodos.harness.budget;

import dev.hodos.harness.seam.Budget;
import dev.hodos.harness.seam.BudgetReading;
import dev.hodos.harness.verb.Context;
import java.util.List;

public final class WeeklyBudget implements Budget {

  private final Limits limits;

  public WeeklyBudget(Context context) {
    this.limits = new Limits(context);
  }

  // The `budget ` line when one is printed, else the last line: the reason no budget was read.
  @Override
  public BudgetReading read() {
    Verdict verdict = limits.run(LimitsMode.BUDGET, "");
    List<String> lines = verdict.lines();
    String line =
        lines.stream()
            .filter(each -> each.startsWith("budget "))
            .findFirst()
            .orElse(lines.getLast());
    return new BudgetReading(line, verdict.exit());
  }

  @Override
  public BudgetReading battery() {
    Verdict verdict = limits.run(LimitsMode.BATTERY, "");
    return new BudgetReading(verdict.lines().getLast(), verdict.exit());
  }
}
