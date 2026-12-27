package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.port.Shapes;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class RulesGate implements TreeGate {

  private static final String ID = "rules";

  private final SortedMap<String, String> files;
  private final Function<SortedMap<String, String>, Shapes> runner;

  public RulesGate(
      SortedMap<String, String> files, Function<SortedMap<String, String>, Shapes> runner) {
    this.files = new TreeMap<>(files);
    this.runner = runner;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "its shapes relate nodes of different pages";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (files.isEmpty()) {
      return GateResult.of(List.of());
    }
    Graph graph = tree.graph();
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream()
            .collect(Collectors.toMap(Node::id, node -> node, (first, _) -> first));
    return GateResult.of(
        runner.apply(files).violations(graph).stream()
            .map(violation -> finding(violation, nodes))
            .distinct()
            .sorted(
                Comparator.comparing(Finding::path)
                    .thenComparingInt(Finding::line)
                    .thenComparing(Finding::message))
            .toList());
  }

  private static Finding finding(Shapes.Violation violation, Map<CanonicalId, Node> nodes) {
    String broken =
        " breaks shape `"
            + violation.shape()
            + "` of `"
            + violation.file()
            + "`: "
            + violation.message();
    Node node = nodes.get(violation.node());
    if (node == null) {
      return new Finding(ID, violation.file(), 1, "`" + violation.node().value() + "`" + broken);
    }
    return new Finding(
        ID,
        node.span().file(),
        node.span().firstLine(),
        node.kind().label() + " `" + node.id().value() + "`" + broken);
  }
}
