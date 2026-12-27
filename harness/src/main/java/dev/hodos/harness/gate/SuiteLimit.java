package dev.hodos.harness.gate;

import java.time.Duration;

// A soft ceiling: an overrun finishes and counts; only three times the ceiling stops a hang.
public final class SuiteLimit {

  private static final Duration CEILING = Duration.ofMinutes(15);

  public Duration ceiling() {
    return CEILING;
  }

  public Duration stop() {
    return CEILING.multipliedBy(3);
  }
}
