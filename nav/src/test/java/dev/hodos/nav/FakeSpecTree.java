package dev.hodos.nav;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public record FakeSpecTree(
    Graph graph, Map<String, String> texts, Map<String, DocumentTree> documents)
    implements SpecTree {

  @Override
  public boolean holds(String path) {
    return texts.containsKey(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    return Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT);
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
