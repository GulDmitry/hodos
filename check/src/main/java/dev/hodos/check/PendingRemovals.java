package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class PendingRemovals {

  private static final String TRUE = "true";

  private PendingRemovals() {}

  static Stream<Edge> of(Graph graph) {
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream()
            .collect(Collectors.toMap(Node::id, Function.identity(), (first, _) -> first));
    return graph.edges().stream()
        .filter(edge -> TRUE.equals(edge.attributes().get(Edge.REMOVES)))
        .filter(edge -> !archived(Optional.ofNullable(nodes.get(edge.from()))));
  }

  private static boolean archived(Optional<Node> change) {
    return change.map(node -> TRUE.equals(node.fields().get(Node.ARCHIVED))).orElse(false);
  }
}
