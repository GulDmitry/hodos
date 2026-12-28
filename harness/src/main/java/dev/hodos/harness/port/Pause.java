package dev.hodos.harness.port;

import java.time.Duration;

@FunctionalInterface
public interface Pause {
  void pause(Duration duration);
}
