package dev.hodos.core.nav;

import java.util.List;

public record Transcript(
    String caseId,
    Arm arm,
    int contextTokens,
    List<Step> steps,
    int hops,
    Outcome outcome,
    Usage usage) {

  public Transcript {
    steps = List.copyOf(steps);
  }
}
