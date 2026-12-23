package dev.hodos.check;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.SpecTree;
import java.util.Set;

record FakeSpecTree(Graph graph, Set<String> otherFiles) implements SpecTree {

  @Override
  public boolean holds(String path) {
    return otherFiles.contains(path);
  }
}
