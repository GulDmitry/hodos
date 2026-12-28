package dev.hodos.core.advise;

import java.util.List;

public record Review(List<Advised> findings, List<Recommendation> others) {
  public Review {
    findings = List.copyOf(findings);
    others = List.copyOf(others);
  }
}
