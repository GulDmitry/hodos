package dev.hodos.core.graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class GraphBuilder {

  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private final List<Diagnostic> diagnostics = new ArrayList<>();

  public GraphBuilder add(Fragment fragment) {
    nodes.addAll(fragment.nodes());
    edges.addAll(fragment.edges());
    diagnostics.addAll(fragment.diagnostics());
    return this;
  }

  public Graph build() {
    Map<CanonicalId, List<Node>> byId =
        nodes.stream()
            .sorted(Comparator.comparing(Node::span))
            .collect(Collectors.groupingBy(Node::id, TreeMap::new, Collectors.toList()));
    List<Node> kept = byId.values().stream().map(List::getFirst).toList();
    Stream<Diagnostic> duplicates =
        byId.entrySet().stream()
            .filter(entry -> entry.getValue().size() > 1)
            .map(entry ->
                new Diagnostic(
                    "duplicate-id",
                    entry.getKey().value(),
                    entry.getValue().stream().map(Node::span).toList()));
    return new Graph(kept, edges, Stream.concat(diagnostics.stream(), duplicates).toList());
  }
}
