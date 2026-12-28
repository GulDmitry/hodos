package dev.hodos.core.profile;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

public record FieldRule(
    String field,
    List<Column> column,
    Optional<EdgeKind> edge,
    List<NodeKind> targets,
    SortedMap<String, String> attributes) {

  public FieldRule {
    column = List.copyOf(column);
    targets = List.copyOf(targets);
    attributes = Collections.unmodifiableSortedMap(new TreeMap<>(attributes));
  }
}
