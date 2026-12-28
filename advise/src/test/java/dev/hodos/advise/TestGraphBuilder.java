package dev.hodos.advise;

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
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

final class TestGraphBuilder {

  private final GraphBuilder graph = new GraphBuilder();

  TestGraphBuilder document(String path, int lines) {
    return add(
        new Node(new CanonicalId(path), NodeKind.DOCUMENT, "spec", new Span(path, 1, lines)));
  }

  TestGraphBuilder node(String path, String id, NodeKind kind, int first, int last) {
    return add(new Node(CanonicalId.declared(path, id), kind, "spec", new Span(path, first, last)));
  }

  TestGraphBuilder fielded(String path, String id, NodeKind kind, Map<String, String> fields) {
    return add(
        new Node(
            CanonicalId.declared(path, id),
            kind,
            "spec",
            new Span(path, 2, 2),
            new TreeMap<>(fields)));
  }

  TestGraphBuilder numbered(String path, String prefix, NodeKind kind, int count, int lines) {
    IntStream.range(0, count)
        .forEach(each ->
            node(path, prefix + (each + 1), kind, 2 + each * lines, 1 + (each + 1) * lines));
    return this;
  }

  TestGraphBuilder link(String from, String to) {
    return edge(from, EdgeKind.LINKS, to, true);
  }

  TestGraphBuilder written(String from, int line, EdgeKind kind, String to, String reference) {
    return add(
        new Edge(
            new CanonicalId(from),
            kind,
            new CanonicalId(to),
            new Span(from, line, line),
            reference,
            reference,
            true,
            Collections.emptySortedMap()));
  }

  TestGraphBuilder edge(String from, EdgeKind kind, String to, boolean resolved) {
    return add(
        new Edge(
            new CanonicalId(from),
            kind,
            new CanonicalId(to),
            new Span(from, 1, 1),
            to,
            to,
            resolved,
            Collections.emptySortedMap()));
  }

  Graph build() {
    return graph.build();
  }

  private TestGraphBuilder add(Node node) {
    graph.add(new Fragment(List.of(node), List.of(), List.of()));
    return this;
  }

  private TestGraphBuilder add(Edge edge) {
    graph.add(new Fragment(List.of(), List.of(edge), List.of()));
    return this;
  }
}
