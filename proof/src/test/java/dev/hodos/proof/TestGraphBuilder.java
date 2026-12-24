package dev.hodos.proof;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Collections;
import java.util.List;

final class TestGraphBuilder {

  private final GraphBuilder graph = new GraphBuilder();

  TestGraphBuilder node(String id, NodeKind kind, String file, int first, int last) {
    graph.add(
        new Fragment(
            List.of(new Node(new CanonicalId(id), kind, "spec", new Span(file, first, last))),
            List.of(),
            List.of()));
    return this;
  }

  TestGraphBuilder edge(String from, EdgeKind kind, String to) {
    graph.add(
        new Fragment(
            List.of(),
            List.of(
                new Edge(
                    new CanonicalId(from),
                    kind,
                    new CanonicalId(to),
                    new Span(from, 1, 1),
                    to,
                    to,
                    true,
                    Collections.emptySortedMap())),
            List.of()));
    return this;
  }

  Graph build() {
    return graph.build();
  }
}
