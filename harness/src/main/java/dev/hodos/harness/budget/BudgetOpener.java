package dev.hodos.harness.budget;

import static dev.hodos.harness.budget.Limits.HUNDRED;
import static dev.hodos.harness.budget.Limits.PREFIX;
import static dev.hodos.harness.budget.Limits.UNREADABLE;

import dev.hodos.harness.budget.UsageReport.Window;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

final class BudgetOpener {

  private final BudgetFile budgets;

  BudgetOpener(BudgetFile budgets) {
    this.budgets = budgets;
  }

  int start(UsageReport usage, Percent points, List<String> out) {
    OpenBudget budget = opened(usage, points, false, null);
    out.add(
        "budget opened: %s points from weekly used %s%% (stop at %s%%)"
            .formatted(
                points.general(),
                budget.baseline().text(),
                budget.baseline().plus(points).general()));
    budgets.write(budget);
    return 0;
  }

  int until(UsageReport usage, Percent target, List<String> out) {
    OpenBudget budget = opened(usage, target.minus(usage.weekly().used()), true, null);
    out.add(
        "budget opened: until weekly used %s%% (%s points from %s%%)"
            .formatted(target.general(), budget.points().general(), budget.baseline().text()));
    budgets.write(budget);
    return 0;
  }

  int untilReset(UsageReport usage, List<String> out) {
    Window weekly = usage.weekly();
    String reset = weekly.resetsAt();
    if (reset == null || reset.isEmpty()) {
      throw new Unreadable(PREFIX + "--until-reset needs the weekly resetsAt, which is missing");
    }
    OpenBudget budget = opened(usage, HUNDRED.minus(weekly.used()), true, reset);
    out.add(
        "budget opened: until the weekly reset %s (%s points from %s%%)"
            .formatted(reset, budget.points().general(), budget.baseline().text()));
    budgets.write(budget);
    return 0;
  }

  int untilRefused(UsageReport usage, List<String> out) {
    Window weekly = usage.weekly();
    OpenBudget budget =
        new OpenBudget(
            weekly.used(),
            Percent.integer(0),
            false,
            null,
            weekly.resetsAt(),
            usage.updatedAt(),
            true);
    out.add(
        "budget opened: until the model refuses (weekly used %s%%, no percent limit)"
            .formatted(budget.baseline().text()));
    budgets.write(budget);
    return 0;
  }

  int add(Percent more, List<String> out) {
    Optional<OpenBudget> open = budgets.read();
    if (open.isEmpty()) {
      out.add(PREFIX + "no budget open (--start N)");
      return UNREADABLE;
    }
    OpenBudget raised = open.get().raisedBy(more);
    out.add(
        "budget raised to %s points from weekly used %s%% (stop at %s%%)"
            .formatted(
                raised.points().general(),
                raised.baseline().text(),
                raised.baseline().plus(raised.points()).general()));
    budgets.write(raised);
    return 0;
  }

  private static OpenBudget opened(
      UsageReport usage, Percent points, boolean until, @Nullable String endsAt) {
    Window weekly = usage.weekly();
    return new OpenBudget(
        weekly.used(), points, until, endsAt, weekly.resetsAt(), usage.updatedAt(), false);
  }

  static Percent points(String argument) {
    return Percent.real(Double.parseDouble(argument));
  }
}
