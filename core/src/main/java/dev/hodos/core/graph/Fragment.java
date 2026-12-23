package dev.hodos.core.graph;

import java.util.List;

public record Fragment(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {

  public Fragment {
    nodes = List.copyOf(nodes);
    edges = List.copyOf(edges);
    diagnostics = List.copyOf(diagnostics);
  }
}
