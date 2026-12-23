package dev.hodos.core.graph;

import java.util.Comparator;
import java.util.List;

/**
 * The typed facts every gate and verb reads: nodes sorted by canonical id, edges by source, kind,
 * target, span, reference and text, diagnostics by their first span, so the same fragments give an
 * equal graph whatever their order.
 */
public record Graph(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {

  private static final Comparator<Diagnostic> DIAGNOSTIC_ORDER =
      Comparator.comparing((Diagnostic diagnostic) -> diagnostic.spans().getFirst())
          .thenComparing(Diagnostic::code)
          .thenComparing(Diagnostic::subject);

  public Graph {
    nodes = nodes.stream().sorted(Comparator.comparing(Node::id)).toList();
    edges = edges.stream().sorted().toList();
    diagnostics = diagnostics.stream().sorted(DIAGNOSTIC_ORDER).toList();
  }
}
