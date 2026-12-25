package dev.hodos.harness.host;

import dev.hodos.harness.port.Pause;
import java.time.Duration;

public final class SleepPause implements Pause {

  // Sleeping and restoring the interrupt flag need the current thread.
  @SuppressWarnings("PMD.DoNotUseThreads")
  @Override
  public void pause(Duration duration) {
    try {
      Thread.sleep(duration);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted during a pause of " + duration, e);
    }
  }
}
