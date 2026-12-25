package dev.hodos.harness.fake;

import dev.hodos.harness.seam.RunningWork;
import java.util.List;

public record FakeRunningWork(List<String> running) implements RunningWork {

  public FakeRunningWork {
    running = List.copyOf(running);
  }

  @Override
  public List<String> orphans() {
    return List.of();
  }

  @Override
  public List<Long> stopDetached() {
    return List.of();
  }

  @Override
  public List<Long> stopRunning() {
    return List.of();
  }
}
