package dev.hodos.core.change;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

final class TestRevisionBuilder {

  private final GraphBuilder graph = new GraphBuilder();
  private final Map<String, String> texts = new HashMap<>();

  static TestRevisionBuilder pay() {
    return new TestRevisionBuilder()
        .page("pay.md", "The system SHALL post.\nThe system SHALL charge.")
        .requirement("pay#requirement:post", "pay.md", 1, 1)
        .requirement("pay#requirement:charge", "pay.md", 2, 2);
  }

  TestRevisionBuilder page(String file, String text) {
    texts.put(file, text);
    return this;
  }

  TestRevisionBuilder requirement(String id, String file, int first, int last) {
    graph.add(
        new Fragment(
            List.of(
                new Node(
                    new CanonicalId(id),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(file, first, last))),
            List.of(),
            List.of()));
    return this;
  }

  TestRevisionBuilder node(String id, NodeKind kind, String file) {
    graph.add(
        new Fragment(
            List.of(new Node(new CanonicalId(id), kind, "spec", new Span(file, 1, 1))),
            List.of(),
            List.of()));
    return this;
  }

  TestRevisionBuilder edge(String from, EdgeKind kind, String to, String reference) {
    graph.add(
        new Fragment(
            List.of(),
            List.of(
                new Edge(
                    new CanonicalId(from),
                    kind,
                    new CanonicalId(to),
                    new Span("s.md", 1, 1),
                    reference,
                    reference)),
            List.of()));
    return this;
  }

  TestRevisionBuilder renamed(String from, String to) {
    graph.add(
        new Fragment(
            List.of(),
            List.of(
                new Edge(
                    new CanonicalId("change"),
                    EdgeKind.SPECIFIES,
                    new CanonicalId(to),
                    new Span("change.md", 1, 1),
                    to,
                    to,
                    true,
                    new TreeMap<>(Map.of(Edge.RENAMED_FROM, from)))),
            List.of()));
    return this;
  }

  SpecTree tree() {
    Graph built = graph.build();
    Map<String, String> documents = Map.copyOf(texts);
    return new Revision(built, documents);
  }

  private record Revision(Graph built, Map<String, String> documents) implements SpecTree {
    @Override
    public Graph graph() {
      return built;
    }

    @Override
    public boolean holds(String path) {
      return documents.containsKey(path);
    }

    @Override
    public Set<NodeKind> kinds() {
      return Set.of(NodeKind.REQUIREMENT);
    }

    @Override
    public Optional<DocumentTree> document(String path) {
      return Optional.empty();
    }

    @Override
    public Optional<String> text(String path) {
      return Optional.ofNullable(documents.get(path));
    }
  }
}
