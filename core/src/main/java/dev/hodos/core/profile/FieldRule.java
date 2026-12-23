package dev.hodos.core.profile;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Optional;

public record FieldRule(String field, Optional<EdgeKind> edge, List<NodeKind> targets) {

  public FieldRule {
    targets = List.copyOf(targets);
  }
}
