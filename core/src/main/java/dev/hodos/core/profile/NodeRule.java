package dev.hodos.core.profile;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Optional;

public record NodeRule(
    NodeKind kind,
    String in,
    String select,
    Optional<String> pattern,
    Optional<String> idPattern,
    Optional<String> headingPattern,
    Optional<String> namespace,
    List<FieldRule> fields) {

  public NodeRule {
    fields = List.copyOf(fields);
  }
}
