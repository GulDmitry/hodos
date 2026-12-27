package dev.hodos.core.advise;

import dev.hodos.core.finding.Finding;
import java.util.List;

public record Advised(Finding finding, List<Recommendation> recommendations) {
  public Advised {
    recommendations = List.copyOf(recommendations);
  }
}
