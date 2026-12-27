package dev.hodos.core.nav;

import dev.hodos.core.port.Usage;
import java.util.List;
import java.util.Optional;

public record Transcript(
    String caseId,
    Arm arm,
    Optional<Variant> variant,
    int contextTokens,
    List<Step> steps,
    int hops,
    Outcome outcome,
    Usage usage) {

  public Transcript {
    steps = List.copyOf(steps);
  }

  public ArmSpec spec() {
    return new ArmSpec(arm, variant);
  }
}
