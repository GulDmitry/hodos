package dev.hodos.harness.budget;

import dev.hodos.harness.budget.UsageReport.Window;
import dev.hodos.harness.verb.Context;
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
  static final String PREFIX = "hodos-loop --limits: ";
  static final int SPENT = 4;
  static final int WINDOW_LOW = 3;
  static final int UNREADABLE = 2;
  static final Percent HUNDRED = Percent.integer(100);

  private final Context context;
  private final BudgetOpener opener;
  private final BudgetCheck check;
  private final UsageCache cache;

  public Limits(Context context) {
    this.context = context;
    BudgetFile budgets = new BudgetFile(context.state());
    opener = new BudgetOpener(budgets);
    check = new BudgetCheck(context, budgets, new StopRules());
    cache = new UsageCache(context);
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
    String raw = mode.opens() ? fresh() : cache.young().orElseGet(this::fresh);
    UsageReport usage = new UsageReports().parse(raw);
    out.add(summary(usage));
    return dispatch(mode, usage, argument, out);
  }

  private String fresh() {
    String raw =
        context
            .ports()
            .usage()
            .report()
            .orElseThrow(() -> new Unreadable(PREFIX + "codexbar failed"));
    cache.keep(raw);
    return raw;
  }

  private int dispatch(LimitsMode mode, UsageReport usage, String argument, List<String> out) {
    return switch (mode) {
      case START -> opener.start(usage, BudgetOpener.points(argument), out);
      case UNTIL -> opener.until(usage, BudgetOpener.points(argument), out);
      case UNTIL_RESET -> opener.untilReset(usage, out);
      case UNTIL_REFUSED -> opener.untilRefused(usage, out);
      case ADD -> opener.add(BudgetOpener.points(argument), out);
      case BUDGET -> check.budget(usage, out);
      case REPORT, BATTERY -> 0;
    };
  }

  private static String summary(UsageReport usage) {
    Window weekly = usage.weekly();
    return "session used %s%% (%s) | weekly used %s%%, left %s%% (%s) | updated %s"
        .formatted(
            usage.session().used().text(),
            orEmpty(usage.session().resetDescription()),
            weekly.used().text(),
            weekly.left().text(),
            orEmpty(weekly.resetDescription()),
            Objects.requireNonNullElse(usage.updatedAt(), "?"));
  }

  private int battery(List<String> out) {
    Optional<String> stop = new StopRules().battery(context.ports().machine().power());
    out.add(stop.orElse("battery above its floor or on AC"));
    return stop.isPresent() ? SPENT : 0;
  }

  private static String orEmpty(@Nullable String text) {
    return Objects.requireNonNullElse(text, "");
  }
}
