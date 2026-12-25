package dev.hodos.harness.gate;

import java.time.Duration;

// A soft ceiling: an overrun finishes and counts; only three times the ceiling stops a hang.
final class SuiteLimit {

  private static final Duration CEILING = Duration.ofMinutes(15);

  Duration ceiling() {
    return CEILING;
  }

  Duration stop() {
    return CEILING.multipliedBy(3);
  }
}
