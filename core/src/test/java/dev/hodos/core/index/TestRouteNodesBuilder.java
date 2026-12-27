package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.TreeMap;

/** An index node and an index edge in {@code a.md}, for the route collector's cases. */
final class TestRouteNodesBuilder {

  private TestRouteNodesBuilder() {}

  static IndexNode node(String id, NodeKind kind) {
    return new IndexNode(id, kind, new Span("a.md", 1, 2), "", 1, "", new TreeMap<>(Map.of()));
  }

  static IndexEdge governs(String from, String to, EdgeKind kind) {
    return new IndexEdge(from, kind, to, new Span("a.md", 1, 2), "", true);
  }
}
