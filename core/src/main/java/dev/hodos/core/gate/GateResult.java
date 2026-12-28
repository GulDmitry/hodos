package dev.hodos.core.gate;

import dev.hodos.core.finding.Finding;
import java.util.List;

public record GateResult(List<Finding> findings, List<String> notices) {

  public GateResult {
    findings = List.copyOf(findings);
    notices = List.copyOf(notices);
  }

  public static GateResult of(List<Finding> findings) {
    return new GateResult(findings, List.of());
  }
}
