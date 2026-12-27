package dev.hodos.core.org.render;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;

final class TestOrgIds {

  private TestOrgIds() {}

  static CanonicalId id(NodeKind kind, String name) {
    return CanonicalId.namespaced("", kind.label(), name);
  }

  static Edge edge(CanonicalId from, EdgeKind kind, CanonicalId to) {
    return new Edge(from, kind, to, new Span("model/workspace.json", 1, 1), to.value(), "");
  }
}
