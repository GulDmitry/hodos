package dev.hodos.adapter.structurizr;

import dev.hodos.core.graph.Graph;
import java.util.Map;
import java.util.TreeMap;

final class TestWorkspaceBuilder {

  private TestWorkspaceBuilder() {}

  static Graph facts(String export) {
    return new WorkspaceLayer(new TreeMap<>(Map.of("model/workspace.json", export))).facts();
  }
}
