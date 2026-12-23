package dev.hodos.core.graph;

import java.util.Comparator;
import java.util.List;

/**
 * The typed facts every gate and verb reads: nodes sorted by canonical id, edges by source, kind,
 * target and span, so the same fragments give an equal graph whatever their order.
 */
public record Graph(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {

  public Graph {
    nodes = nodes.stream().sorted(Comparator.comparing(Node::id)).toList();
    edges = edges.stream().sorted().toList();
    diagnostics = List.copyOf(diagnostics);
  }
}
