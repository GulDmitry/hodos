package dev.hodos.loop.host;

import dev.hodos.loop.port.Pause;
import java.time.Duration;

public final class SleepPause implements Pause {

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
