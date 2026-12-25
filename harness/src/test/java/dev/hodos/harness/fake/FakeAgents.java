package dev.hodos.harness.fake;

import dev.hodos.harness.seam.Agents;
import java.util.List;

public record FakeAgents(List<String> live) implements Agents {

  public FakeAgents {
    live = List.copyOf(live);
  }

  @Override
  public List<Long> processes() {
    return List.of();
  }

  @Override
  public List<Long> stop() {
    return List.of();
  }
}
