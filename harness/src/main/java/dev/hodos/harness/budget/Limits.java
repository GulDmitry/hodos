package dev.hodos.harness.budget;

import dev.hodos.harness.budget.UsageReport.Window;
import dev.hodos.harness.verb.Context;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

// The weekly and session usage, and the budget opened, raised or read against it.
public final class Limits {

  static final String REFUSED = "refused";

  private static final Pattern NUMBER = Pattern.compile("\\d+(\\.\\d+)?");
  private static final String PREFIX = "hodos-loop --limits: ";
  private static final int SPENT = 4;
  private static final int WINDOW_LOW = 3;
  private static final int UNREADABLE = 2;
  private static final Percent HUNDRED = Percent.integer(100);

  private final Context context;
  private final BudgetFile budgets;
  private final StopRules rules = new StopRules();

  public Limits(Context context) {
    this.context = context;
    this.budgets = new BudgetFile(context.state());
  }

  public Verdict run(LimitsMode mode, String argument) {
    List<String> out = new ArrayList<>();
    int exit;
    try {
      exit = mode == LimitsMode.BATTERY ? battery(out) : read(mode, argument, out);
    } catch (Unreadable e) {
      out.add(e.getMessage());
      exit = UNREADABLE;
    }
    if (exit == 0 && mode.opens()) {
      context.state().remove(REFUSED);
    }
    return new Verdict(out, exit);
  }

  private int read(LimitsMode mode, String argument, List<String> out) {
    if (mode.numeric() && !NUMBER.matcher(argument).matches()) {
      out.add(PREFIX + mode.flag() + " needs a number, got '" + argument + "'");
      return UNREADABLE;
    }
    String raw =
        context
            .ports()
            .usage()
            .report()
            .orElseThrow(() -> new Unreadable(PREFIX + "codexbar failed"));
    UsageReport usage = new UsageReports().parse(raw);
    Window weekly = usage.weekly();
    out.add(
        "session used %s%% (%s) | weekly used %s%%, left %s%% (%s) | updated %s"
            .formatted(
                usage.session().used().text(),
                orEmpty(usage.session().resetDescription()),
                weekly.used().text(),
                weekly.left().text(),
                orEmpty(weekly.resetDescription()),
                Objects.requireNonNullElse(usage.updatedAt(), "?")));
    return switch (mode) {
      case START -> start(usage, points(argument), out);
      case UNTIL -> until(usage, points(argument), out);
      case UNTIL_RESET -> untilReset(usage, out);
      case UNTIL_REFUSED -> untilRefused(usage, out);
      case ADD -> add(points(argument), out);
      case BUDGET -> budget(usage, out);
      case REPORT, BATTERY -> 0;
    };
  }

  private int start(UsageReport usage, Percent points, List<String> out) {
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

  private int until(UsageReport usage, Percent target, List<String> out) {
    OpenBudget budget = opened(usage, target.minus(usage.weekly().used()), true, null);
    out.add(
        "budget opened: until weekly used %s%% (%s points from %s%%)"
            .formatted(target.general(), budget.points().general(), budget.baseline().text()));
    budgets.write(budget);
    return 0;
  }

  private int untilReset(UsageReport usage, List<String> out) {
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

  private int untilRefused(UsageReport usage, List<String> out) {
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

  private int add(Percent more, List<String> out) {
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

  private int budget(UsageReport usage, List<String> out) {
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
    Optional<String> stop = rules.reset(budget, context.ports().clock().instant());
    if (stop.isEmpty() && !budget.until() && spent.compareTo(budget.points()) >= 0) {
      stop = Optional.of("STOP-BUDGET: budget spent");
    }
    if (stop.isEmpty()) {
      Percent floor =
          budget.until()
              ? HUNDRED.minus(budget.baseline()).minus(budget.points())
              : StopRules.WEEKLY_FLOOR;
      stop = rules.weekly(weekly, floor);
    }
    if (stop.isPresent()) {
      out.add(stop.get());
      return SPENT;
    }
    return window(usage, out);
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

  private int battery(List<String> out) {
    Optional<String> stop = rules.battery(context.ports().machine().power());
    out.add(stop.orElse("battery above its floor or on AC"));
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

  private static OpenBudget opened(
      UsageReport usage, Percent points, boolean until, @Nullable String endsAt) {
    Window weekly = usage.weekly();
    return new OpenBudget(
        weekly.used(), points, until, endsAt, weekly.resetsAt(), usage.updatedAt(), false);
  }

  private static Percent points(String argument) {
    return Percent.real(Double.parseDouble(argument));
  }

  private static String orEmpty(@Nullable String text) {
    return Objects.requireNonNullElse(text, "");
  }
}
