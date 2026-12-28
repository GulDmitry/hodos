package dev.hodos.cli;

import dev.hodos.core.advise.Recommendation;
import java.util.List;
import java.util.Optional;

record FirstOfKind(String kind) {

  Optional<Recommendation> of(List<Recommendation> recommendations) {
    return recommendations.stream().filter(each -> each.kind().equals(kind)).findFirst();
  }
}
