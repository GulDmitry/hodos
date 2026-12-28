package dev.hodos.core.port;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.DocumentTree;
import java.util.Optional;
import java.util.Set;

record FakeGraphTree(Graph graph) implements SpecTree {

  @Override
  public boolean holds(String path) {
    return true;
  }

  @Override
  public Set<NodeKind> kinds() {
    return Set.of();
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return Optional.empty();
  }

  @Override
  public Optional<String> text(String path) {
    return Optional.empty();
  }
}
