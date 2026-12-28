package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class OperationsGate implements TreeGate {

  private static final String ID = "operations";
  private static final String NAMESPACE = NodeKind.OPERATION.label() + ":";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares each operation of an API description with the requirements that name it";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.OPERATION)) {
      return new GateResult(
          List.of(), List.of("no API description was read, so no operation was checked"));
    }
    Graph graph = tree.graph();
    Set<CanonicalId> removed = PendingRemovals.of(graph).map(Edge::to).collect(Collectors.toSet());
    List<Edge> specifies =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.SPECIFIES)
            .filter(edge -> edge.to().local().orElse("").startsWith(NAMESPACE))
            .toList();
    Set<CanonicalId> specified =
        specifies.stream().filter(Edge::resolved).map(Edge::to).collect(Collectors.toSet());
    Stream<Finding> unspecified =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.OPERATION)
            .filter(node -> !specified.contains(node.id()))
            .map(node ->
                new Finding(
                    ID,
                    node.span().file(),
                    node.span().firstLine(),
                    "operation `"
                        + title(node.id())
                        + "` of `"
                        + node.span().file()
                        + "` is specified by no requirement"));
    Stream<Finding> missing =
        specifies.stream()
            .filter(edge -> !edge.resolved() && !removed.contains(edge.from()))
            .map(edge ->
                new Finding(
                    ID,
                    edge.span().file(),
                    edge.span().firstLine(),
                    "operation `"
                        + edge.reference()
                        + "` of `"
                        + edge.from().value()
                        + "` is held by no contract"));
    return GateResult.of(
        Stream.concat(unspecified, missing)
            .distinct()
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static String title(CanonicalId id) {
    return id.local().orElse("").substring(NAMESPACE.length());
  }
}
