package dev.hodos.core.port;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import java.util.List;

/** What one page of a tree holds: its nodes, the edges written in it and its diagnostics. */
public record SpecPage(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {

  public SpecPage {
    nodes = List.copyOf(nodes);
    edges = List.copyOf(edges);
    diagnostics = List.copyOf(diagnostics);
  }
}
