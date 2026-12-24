package dev.hodos.advise;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

record FakeSpecTree(Graph graph, Map<String, DocumentTree> documents) implements SpecTree {

  @Override
  public boolean holds(String path) {
    return documents.containsKey(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    return Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT, NodeKind.DECISION);
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return Optional.ofNullable(documents.get(path));
  }

  @Override
  public Optional<String> text(String path) {
    return Optional.empty();
  }
}
