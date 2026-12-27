package dev.hodos.nav;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

final class TestChangesBuilder {

  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private final Map<String, DocumentTree> documents = new HashMap<>();

  TestChangesBuilder change(String name, String sentence) {
    return proposal(name, sentence, Map.of(Node.ARCHIVED, "true"));
  }

  TestChangesBuilder proposal(String name, String sentence, Map<String, String> fields) {
    String file = "changes/archive/" + name + "/proposal.md";
    nodes.add(
        new Node(
            new CanonicalId("changes/archive#change:" + name),
            NodeKind.CHANGE,
            "spec",
            new Span(file, 1, 3),
            new TreeMap<>(fields)));
    documents.put(
        file,
        new DocumentTree(
            file,
            Optional.empty(),
            List.of(
                new Heading(1, List.of(new Text(name, new Span(file, 1, 1))), new Span(file, 1, 1)),
                new Passage(
                    List.of(new Text(sentence, new Span(file, 3, 3))), new Span(file, 3, 3)))));
    return this;
  }

  TestChangesBuilder delta(
      String name, String requirement, String title, Map<String, String> attributes) {
    edges.add(
        new Edge(
            new CanonicalId("changes/archive#change:" + name),
            EdgeKind.SPECIFIES,
            new CanonicalId(requirement),
            new Span("changes/archive/" + name + "/specs/check/spec.md", 1, 1),
            "Requirement: " + title,
            title,
            true,
            new TreeMap<>(attributes)));
    return this;
  }

  List<Node> nodes() {
    return nodes;
  }

  List<Edge> edges() {
    return edges;
  }

  Map<String, DocumentTree> documents() {
    return documents;
  }
}
