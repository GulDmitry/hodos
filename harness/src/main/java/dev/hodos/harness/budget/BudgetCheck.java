package dev.hodos.harness.budget;

import static dev.hodos.harness.budget.Limits.HUNDRED;
import static dev.hodos.harness.budget.Limits.PREFIX;
import static dev.hodos.harness.budget.Limits.REFUSED;
import static dev.hodos.harness.budget.Limits.SPENT;
import static dev.hodos.harness.budget.Limits.UNREADABLE;
import static dev.hodos.harness.budget.Limits.WINDOW_LOW;

import dev.hodos.harness.budget.UsageReport.Window;
import dev.hodos.harness.verb.Context;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

final class BudgetCheck {

  private final Context context;
  private final BudgetFile budgets;
  private final StopRules rules;

  BudgetCheck(Context context, BudgetFile budgets, StopRules rules) {
    this.context = context;
    this.budgets = budgets;
    this.rules = rules;
  }

  int budget(UsageReport usage, List<String> out) {
    Optional<OpenBudget> open = budgets.read();
    if (open.isEmpty()) {
      out.add(PREFIX + "no budget open (--start N)");
      return UNREADABLE;
    }
    OpenBudget budget = open.get();
    if (budget.refused()) {
      return untilRefusedBudget(usage, out);
    }
    Window weekly = usage.weekly();
    Percent spent = spent(budget, weekly);
    out.add(
        "budget %s: spent %s, left %s (opened at weekly %s%%, %s)"
            .formatted(
                budget.points().general(),
                spent.general(),
                budget.points().minus(spent).general(),
                budget.baseline().text(),
                Objects.requireNonNullElse(budget.since(), "None")));
    Optional<String> stop = stop(budget, weekly, spent);
    if (stop.isPresent()) {
      out.add(stop.get());
      return SPENT;
    }
    return window(usage, out);
  }

  private Optional<String> stop(OpenBudget budget, Window weekly, Percent spent) {
    Optional<String> reset = rules.reset(budget, context.ports().clock().instant());
    if (reset.isPresent()) {
      return reset;
    }
    if (!budget.until() && spent.compareTo(budget.points()) >= 0) {
      return Optional.of("STOP-BUDGET: budget spent");
    }
    Percent floor =
        budget.until()
            ? HUNDRED.minus(budget.baseline()).minus(budget.points())
            : StopRules.WEEKLY_FLOOR;
    return rules.weekly(weekly, floor);
  }

  private int untilRefusedBudget(UsageReport usage, List<String> out) {
    out.add("budget until refused: weekly used %s%%".formatted(usage.weekly().used().text()));
    Optional<String> stop =
        context
            .state()
            .read(REFUSED)
            .map(text -> "STOP-REFUSED: " + text)
            .or(() -> rules.battery(context.ports().machine().power()));
    stop.ifPresent(out::add);
    return stop.isPresent() ? SPENT : 0;
  }

  private int window(UsageReport usage, List<String> out) {
    Optional<String> battery = rules.battery(context.ports().machine().power());
    if (battery.isPresent()) {
      out.add(battery.get());
      return SPENT;
    }
    Optional<String> session = rules.session(usage.session());
    if (session.isPresent()) {
      out.add(session.get());
      return WINDOW_LOW;
    }
    return 0;
  }

  // A reset since the budget opened starts a new week: the old week's rest counts as spent.
  private static Percent spent(OpenBudget budget, Window weekly) {
    boolean newWeek =
        Duration.between(Instants.of(budget.resetsAt()), Instants.of(weekly.resetsAt()))
                    .compareTo(Duration.ofDays(1))
                > 0
            || weekly.used().compareTo(budget.baseline()) < 0;
    return newWeek
        ? HUNDRED.minus(budget.baseline()).plus(weekly.used())
        : weekly.used().minus(budget.baseline());
  }
}
