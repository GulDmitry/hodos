package dev.hodos.harness.fake;

import dev.hodos.harness.seam.Agents;
import java.util.List;

public record FakeAgents(List<String> live, List<Long> processes) implements Agents {

  public FakeAgents {
    live = List.copyOf(live);
    processes = List.copyOf(processes);
  }

  public FakeAgents(List<String> live) {
    this(live, List.of());
  }

  @Override
  public List<Long> stop() {
    return List.of();
  }
}
