package dev.hodos.core.graph;

import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;

public record Fragment(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {

  public static final Fragment EMPTY = new Fragment(List.of(), List.of(), List.of());

  public Fragment {
    nodes = List.copyOf(nodes);
    edges = List.copyOf(edges);
    diagnostics = List.copyOf(diagnostics);
  }

  /** The files that hold a node or an edge of the fragment. */
  public SortedSet<String> files() {
    return new TreeSet<>(
        Stream.concat(
                nodes.stream().map(node -> node.span().file()),
                edges.stream().map(edge -> edge.span().file()))
            .toList());
  }

  /** What the fragment holds in one file. */
  public Fragment in(String file) {
    return new Fragment(
        nodes.stream().filter(node -> node.span().file().equals(file)).toList(),
        edges.stream().filter(edge -> edge.span().file().equals(file)).toList(),
        diagnostics.stream()
            .filter(diagnostic -> diagnostic.spans().getFirst().file().equals(file))
            .toList());
  }
}
