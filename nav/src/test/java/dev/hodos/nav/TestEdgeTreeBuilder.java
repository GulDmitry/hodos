package dev.hodos.nav;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

final class TestEdgeTreeBuilder {

  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();

  TestEdgeTreeBuilder() {
    node("d#decision:use-a-store", NodeKind.DECISION, "Use a store");
    node("check#requirement:a", NodeKind.REQUIREMENT, "Alpha rule");
    node("check#requirement:b", NodeKind.REQUIREMENT, "Beta rule");
  }

  TestEdgeTreeBuilder node(String id, NodeKind kind, String title) {
    nodes.add(
        new Node(
            new CanonicalId(id),
            kind,
            "spec",
            new Span("d.md", 1, 1),
            new TreeMap<>(Map.of("title", title))));
    return this;
  }

  TestEdgeTreeBuilder edge(String from, EdgeKind kind, String to, Map<String, String> attributes) {
    edges.add(
        new Edge(
            new CanonicalId(from),
            kind,
            new CanonicalId(to),
            new Span("d.md", 1, 1),
            to,
            to,
            true,
            new TreeMap<>(attributes)));
    return this;
  }

  SpecTree tree() {
    return new FakeSpecTree(new Graph(nodes, edges, List.of()), Map.of(), Map.of());
  }
}
