package dev.hodos.advise;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

record FakeSpecTree(
    Graph graph,
    Map<String, DocumentTree> documents,
    SortedMap<String, String> aliases,
    Map<String, String> texts)
    implements SpecTree {

  FakeSpecTree(Graph graph, Map<String, DocumentTree> documents) {
    this(graph, documents, new TreeMap<>(), Map.of());
  }

  FakeSpecTree(
      Graph graph, Map<String, DocumentTree> documents, SortedMap<String, String> aliases) {
    this(graph, documents, aliases, Map.of());
  }

  @Override
  public boolean holds(String path) {
    return documents.containsKey(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    return graph.nodes().stream().map(Node::kind).collect(Collectors.toSet());
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return Optional.ofNullable(documents.get(path));
  }

  @Override
  public Optional<String> text(String path) {
    return Optional.ofNullable(texts.get(path));
  }
}
