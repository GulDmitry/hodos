package dev.hodos.core.graph;

import java.util.List;

public record Fragment(List<Node> nodes, List<Edge> edges) {

  public Fragment {
    nodes = List.copyOf(nodes);
    edges = List.copyOf(edges);
  }
}
