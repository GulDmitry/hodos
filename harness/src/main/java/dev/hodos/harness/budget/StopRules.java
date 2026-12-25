package dev.hodos.harness.budget;

import dev.hodos.harness.budget.UsageReport.Window;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Each stop with its STOP word, as the installed script printed it.
final class StopRules {

  static final Percent WEEKLY_FLOOR = Percent.integer(2);
  static final Percent SESSION_FLOOR = Percent.integer(5);
  static final Percent BATTERY_FLOOR = Percent.integer(20);

  private static final Pattern BATTERY =
      Pattern.compile("(\\d+)%; (discharging|charging|charged|finishing charge|AC attached)");

  Optional<String> battery(String power) {
    Matcher found = BATTERY.matcher(power);
    if (found.find()
        && power.contains("Battery Power")
        && Long.parseLong(found.group(1)) <= (long) BATTERY_FLOOR.value()) {
      return Optional.of(
          "STOP-BATTERY: battery %s%% <= %s%% on battery power"
              .formatted(found.group(1), BATTERY_FLOOR.general()));
    }
    return Optional.empty();
  }

  Optional<String> session(Window session) {
    if (session.left().compareTo(SESSION_FLOOR) <= 0) {
      return Optional.of(
          "STOP-SESSION: session left %s%% <= %s%%; %s"
              .formatted(session.left().text(), SESSION_FLOOR.general(), resets(session)));
    }
    return Optional.empty();
  }

  Optional<String> weekly(Window weekly, Percent floor) {
    if (weekly.left().compareTo(floor) <= 0) {
      return Optional.of(
          "STOP-WEEKLY: weekly left %s%% <= %s%%".formatted(weekly.left().text(), floor.general()));
    }
    return Optional.empty();
  }

  Optional<String> reset(OpenBudget budget, Instant now) {
    if (budget.endsAt() == null) {
      return Optional.empty();
    }
    Instant end = Instants.of(budget.endsAt());
    if (now.compareTo(end) >= 0) {
      return Optional.of("STOP-RESET: now %s >= weekly reset %s".formatted(now, end));
    }
    return Optional.empty();
  }

  private static String resets(Window window) {
    return "resets %s (%s)"
        .formatted(
            Objects.requireNonNullElse(window.resetsAt(), "?"),
            Objects.requireNonNullElse(window.resetDescription(), ""));
  }
}
