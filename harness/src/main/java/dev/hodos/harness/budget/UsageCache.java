package dev.hodos.harness.budget;

import dev.hodos.harness.verb.Context;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Optional;

// codexbar takes about 10 s per read; a reading this young serves every check that only watches
// the budget, so a tick stays fast. A mode that opens a budget reads anew.
final class UsageCache {

  static final Duration MAXIMUM_AGE = Duration.ofSeconds(90);
  private static final String FILE = "usage-cache";

  private final Context context;

  UsageCache(Context context) {
    this.context = context;
  }

  Optional<String> young() {
    return context
        .state()
        .read(FILE)
        .flatMap(text -> {
          int end = text.indexOf('\n');
          return end < 0
              ? Optional.empty()
              : stamped(text.substring(0, end), text.substring(end + 1));
        });
  }

  void keep(String raw) {
    context.state().write(FILE, context.ports().clock().instant() + "\n" + raw);
  }

  private Optional<String> stamped(String stamp, String raw) {
    try {
      Duration age = Duration.between(Instant.parse(stamp), context.ports().clock().instant());
      return age.isNegative() || age.compareTo(MAXIMUM_AGE) > 0
          ? Optional.empty()
          : Optional.of(raw);
    } catch (DateTimeParseException _) {
      return Optional.empty();
    }
  }
}
