package dev.hodos.core.advise;

import java.util.List;

public record Recommendation(
    String kind, List<String> targets, String change, List<String> clears, Evidence evidence) {

  public Recommendation {
    targets = List.copyOf(targets);
    clears = List.copyOf(clears);
  }
}
