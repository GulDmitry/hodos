package dev.hodos.adapter.profile;

import java.util.List;
import tools.jackson.databind.JsonNode;

record GraphEntries(List<JsonNode> nodes, List<JsonNode> edges, List<JsonNode> diagnostics) {

  GraphEntries {
    nodes = List.copyOf(nodes);
    edges = List.copyOf(edges);
    diagnostics = List.copyOf(diagnostics);
  }
}
