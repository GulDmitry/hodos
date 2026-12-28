package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ShapeGate implements TreeGate {

  private static final String ID = "shape";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it decides from all pages whether the profile carries `when`, `then` and `purpose`";
  }

  @Override
  public GateResult run(SpecTree tree) {
    List<Node> nodes = tree.graph().nodes();
    List<Span> scenarios = of(nodes, NodeKind.SCENARIO).map(Node::span).toList();
    boolean scenarioKind = tree.kinds().contains(NodeKind.SCENARIO);
    Stream<Finding> requirements =
        of(nodes, NodeKind.REQUIREMENT)
            .filter(_ -> scenarioKind)
            .filter(requirement ->
                scenarios.stream().noneMatch(scenario -> inside(scenario, requirement.span())))
            .map(requirement -> finding(requirement, "requirement", "no scenario"));
    boolean clauseFields = carried(nodes, NodeKind.SCENARIO, "when", "then");
    boolean purposeField = carried(nodes, NodeKind.CAPABILITY, "purpose");
    Stream<Finding> clauses =
        of(nodes, NodeKind.SCENARIO)
            .filter(_ -> clauseFields)
            .filter(scenario -> missing(scenario, "when") || missing(scenario, "then"))
            .map(scenario ->
                finding(
                    scenario,
                    "scenario",
                    Stream.of("when", "then")
                        .filter(clause -> missing(scenario, clause))
                        .map(clause -> "no " + clause.toUpperCase(Locale.ROOT))
                        .collect(Collectors.joining(" and "))));
    Stream<Finding> purposes =
        of(nodes, NodeKind.CAPABILITY)
            .filter(_ -> purposeField)
            .filter(capability -> missing(capability, "purpose"))
            .map(capability -> finding(capability, "capability", "no Purpose"));
    return new GateResult(
        Stream.of(requirements, clauses, purposes)
            .flatMap(each -> each)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList(),
        Stream.of(
                notice(
                    !scenarioKind,
                    "the profile gives no scenarios, so no requirement was checked for one"),
                notice(
                    !clauseFields && of(nodes, NodeKind.SCENARIO).findAny().isPresent(),
                    "no scenario carries the field `when` or `then`, so no clause was checked"),
                notice(
                    !purposeField && of(nodes, NodeKind.CAPABILITY).findAny().isPresent(),
                    "no capability carries the field `purpose`, so no Purpose was checked"))
            .flatMap(Optional::stream)
            .toList());
  }

  private static Optional<String> notice(boolean holds, String text) {
    return Optional.of(text).filter(_ -> holds);
  }

  private static boolean carried(List<Node> nodes, NodeKind kind, String... fields) {
    return of(nodes, kind)
        .anyMatch(node -> Stream.of(fields).anyMatch(field -> !missing(node, field)));
  }

  private static Stream<Node> of(List<Node> nodes, NodeKind kind) {
    return nodes.stream().filter(node -> node.kind() == kind);
  }

  private static boolean inside(Span inner, Span outer) {
    return inner.file().equals(outer.file())
        && inner.firstLine() > outer.firstLine()
        && inner.lastLine() <= outer.lastLine();
  }

  private static boolean missing(Node node, String field) {
    return node.fields().getOrDefault(field, "").isBlank();
  }

  private static Finding finding(Node node, String kind, String lacks) {
    return new Finding(
        ID,
        node.span().file(),
        node.span().firstLine(),
        kind + " `" + node.id().value() + "` holds " + lacks);
  }
}
