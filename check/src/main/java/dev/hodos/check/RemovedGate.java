package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class RemovedGate implements Gate {

  private static final String ID = "removed";
  private static final String TRUE = "true";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream()
            .collect(Collectors.toMap(Node::id, Function.identity(), (first, _) -> first));
    return GateResult.of(
        graph.edges().stream()
            .filter(edge -> TRUE.equals(edge.attributes().get(Edge.REMOVES)))
            .filter(edge -> !archived(Optional.ofNullable(nodes.get(edge.from()))))
            .flatMap(removal ->
                graph.edges().stream()
                    .filter(edge -> edge.kind() == EdgeKind.SPECIFIES && edge.resolved())
                    .filter(edge -> edge.from().equals(removal.to()))
                    .flatMap(edge -> Stream.ofNullable(nodes.get(edge.to())))
                    .map(alive -> finding(removal, alive)))
            .distinct()
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static boolean archived(Optional<Node> change) {
    return change.map(node -> TRUE.equals(node.fields().get(Node.ARCHIVED))).orElse(false);
  }

  private static Finding finding(Edge removal, Node alive) {
    String local = alive.id().local().orElse(alive.id().value());
    return new Finding(
        ID,
        alive.span().file(),
        alive.span().firstLine(),
        alive.kind().label()
            + " `"
            + local.substring(local.indexOf(':') + 1)
            + "` of `"
            + alive.span().file()
            + "` still realizes `"
            + removal.to().value()
            + "`, which change `"
            + removal.from().value()
            + "` removes");
  }
}
