package dev.hodos.cli.compose;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public record FakeSpecTree(Graph graph, Map<String, String> texts) implements SpecTree {

  @Override
  public boolean holds(String path) {
    return texts.containsKey(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    return Set.of(NodeKind.values());
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return Optional.empty();
  }

  @Override
  public Optional<String> text(String path) {
    return Optional.ofNullable(texts.get(path));
  }
}
