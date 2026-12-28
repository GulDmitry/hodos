package dev.hodos.harness.launch;

import java.util.Locale;
import java.util.Optional;

// The context a session may fill before an agent launch is refused, and at which it hands off.
public enum Pace {
  BALANCED(150_000, 85_000),
  TURBO(600_000, 400_000);

  private final long launchLimit;
  private final long handoff;

  Pace(long launchLimit, long handoff) {
    this.launchLimit = launchLimit;
    this.handoff = handoff;
  }

  public static Optional<Pace> named(String word) {
    for (Pace pace : values()) {
      if (pace.word().equals(word)) {
        return Optional.of(pace);
      }
    }
    return Optional.empty();
  }

  public String word() {
    return name().toLowerCase(Locale.ROOT);
  }

  public long launchLimit() {
    return launchLimit;
  }

  public long handoff() {
    return handoff;
  }
}
