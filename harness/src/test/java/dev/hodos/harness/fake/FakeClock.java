package dev.hodos.harness.fake;

import dev.hodos.harness.port.Pause;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;

// A pause moves the clock instead of waiting.
public final class FakeClock implements InstantSource, Pause {

  private Instant now;

  public FakeClock(Instant now) {
    this.now = now;
  }

  @Override
  public Instant instant() {
    return now;
  }

  @Override
  public void pause(Duration duration) {
    now = now.plus(duration);
  }
}
