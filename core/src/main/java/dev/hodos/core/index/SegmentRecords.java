package dev.hodos.core.index;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import java.util.Arrays;

final class SegmentRecords {

  private SegmentRecords() {}

  static IndexEdge edge(Edge edge) {
    return new IndexEdge(
        edge.from().value(),
        edge.kind(),
        edge.to().value(),
        edge.span(),
        edge.text(),
        edge.resolved());
  }

  static IndexTerm term(Node node) {
    return new IndexTerm(
        node.fields().getOrDefault("title", node.id().local().orElse(node.id().value())),
        Arrays.stream(node.fields().getOrDefault("aliases", "").split(","))
            .map(alias -> alias.replace("`", "").strip())
            .filter(alias -> !alias.isEmpty())
            .toList(),
        node.id().value());
  }
}
