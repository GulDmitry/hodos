package dev.hodos.core.port;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import java.util.List;

/** What one page of a tree holds: its nodes, the edges written in it and its diagnostics. */
public record SpecPage(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {

  /** The page of a graph that a path names. */
  public static SpecPage of(Graph graph, String path) {
    return new SpecPage(
        graph.nodes().stream().filter(node -> node.span().file().equals(path)).toList(),
        graph.edges().stream().filter(edge -> edge.span().file().equals(path)).toList(),
        graph.diagnostics().stream()
            .filter(diagnostic -> diagnostic.spans().getFirst().file().equals(path))
            .toList());
  }

  public SpecPage {
    nodes = List.copyOf(nodes);
    edges = List.copyOf(edges);
    diagnostics = List.copyOf(diagnostics);
  }
}
