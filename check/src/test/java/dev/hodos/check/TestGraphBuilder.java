package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

final class TestGraphBuilder {

  private final GraphBuilder graph = new GraphBuilder();

  TestGraphBuilder document(String path, String... anchors) {
    graph.add(
        new Fragment(
            List.of(
                new Node(new CanonicalId(path), NodeKind.DOCUMENT, "spec", new Span(path, 1, 1))),
            List.of(),
            List.of()));
    Arrays.stream(anchors)
        .map(anchor ->
            new Node(
                CanonicalId.declared(path, anchor), NodeKind.SECTION, "spec", new Span(path, 1, 1)))
        .forEach(section -> graph.add(new Fragment(List.of(section), List.of(), List.of())));
    return this;
  }

  TestGraphBuilder node(String id, NodeKind kind) {
    graph.add(
        new Fragment(
            List.of(new Node(new CanonicalId(id), kind, "spec", new Span(id, 1, 1))),
            List.of(),
            List.of()));
    return this;
  }

  TestGraphBuilder node(CanonicalId id, NodeKind kind, Span span) {
    graph.add(new Fragment(List.of(new Node(id, kind, "spec", span)), List.of(), List.of()));
    return this;
  }

  TestGraphBuilder node(CanonicalId id, NodeKind kind, Span span, Map<String, String> fields) {
    graph.add(
        new Fragment(
            List.of(new Node(id, kind, "spec", span, new TreeMap<>(fields))),
            List.of(),
            List.of()));
    return this;
  }

  TestGraphBuilder edge(Edge edge) {
    graph.add(new Fragment(List.of(), List.of(edge), List.of()));
    return this;
  }

  TestGraphBuilder diagnostic(String code, String subject, Span... spans) {
    graph.add(
        new Fragment(List.of(), List.of(), List.of(new Diagnostic(code, subject, List.of(spans)))));
    return this;
  }

  TestGraphBuilder link(String from, int line, String reference, String to) {
    graph.add(
        new Fragment(
            List.of(),
            List.of(
                new Edge(
                    new CanonicalId(from),
                    EdgeKind.LINKS,
                    new CanonicalId(to),
                    new Span(from, line, line),
                    reference,
                    reference)),
            List.of()));
    return this;
  }

  TestGraphBuilder mention(String from, int line, String to) {
    graph.add(
        new Fragment(
            List.of(),
            List.of(
                new Edge(
                    new CanonicalId(from),
                    EdgeKind.MENTIONS,
                    new CanonicalId(to),
                    new Span(from, line, line),
                    to,
                    to)),
            List.of()));
    return this;
  }

  TestGraphBuilder unfollowable(String from, int line, String reference) {
    graph.add(
        new Fragment(
            List.of(),
            List.of(),
            List.of(
                new Diagnostic(
                    "unfollowable-link", reference, List.of(new Span(from, line, line))))));
    return this;
  }

  TestGraphBuilder ledgerIn(String first, String second) {
    return node(
            new CanonicalId(first + "#term:ledger"),
            NodeKind.TERM,
            new Span(first, 5, 5),
            Map.of("definition", "The book of all postings."))
        .node(
            new CanonicalId(second + "#term:ledger"),
            NodeKind.TERM,
            new Span(second, 8, 8),
            Map.of("definition", "The list of parcels."));
  }

  FakeSpecTree tree(Set<NodeKind> kinds) {
    return new FakeSpecTree(build(), Set.of(), kinds, Map.of(), Map.of());
  }

  Graph build() {
    return graph.build();
  }
}
