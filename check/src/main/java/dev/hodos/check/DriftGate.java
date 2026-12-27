package dev.hodos.check;

import dev.hodos.core.change.Fingerprints;
import dev.hodos.core.change.Revision;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.port.Symbols;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class DriftGate implements TreeGate {

  private static final String ID = "drift";

  private final Optional<Revision> earlier;
  private final Symbols later;

  public DriftGate(Optional<Revision> earlier, Symbols later) {
    this.earlier = earlier;
    this.later = later;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares the requirements of two revisions with the code they name";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (earlier.isEmpty()) {
      return new GateResult(
          List.of(),
          List.of("no earlier revision was given with `--since`, so drift was not read"));
    }
    Revision before = earlier.get();
    Map<CanonicalId, Node> was = requirements(before.tree().graph());
    Fingerprints then = new Fingerprints(before.tree());
    Fingerprints now = new Fingerprints(tree);
    Graph current = tree.graph();
    Graph earlierGraph = before.tree().graph();
    return GateResult.of(
        requirements(current).values().stream()
            .flatMap(node ->
                Optional.ofNullable(was.get(node.id())).stream()
                    .flatMap(prior ->
                        drifted(node, prior, current, earlierGraph, before, then, now).stream()))
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private Optional<Finding> drifted(
      Node node,
      Node prior,
      Graph current,
      Graph earlierGraph,
      Revision before,
      Fingerprints then,
      Fingerprints now) {
    SortedSet<String> named = named(node.id(), current, earlierGraph);
    SortedSet<String> changed =
        named.stream()
            .filter(symbol -> !before.symbols().text(symbol).equals(later.text(symbol)))
            .collect(Collectors.toCollection(TreeSet::new));
    boolean reworded = !then.of(prior).equals(now.of(node));
    return drift(node, named, changed, reworded);
  }

  private static Optional<Finding> drift(
      Node node, SortedSet<String> named, SortedSet<String> changed, boolean reworded) {
    if (named.isEmpty() || reworded == !changed.isEmpty()) {
      return Optional.empty();
    }
    String message =
        reworded
            ? "requirement `"
                + node.id().value()
                + "` was reworded while the code it names stood still: "
                + quoted(named)
            : "the code requirement `"
                + node.id().value()
                + "` names changed while its text stood still: "
                + quoted(changed);
    return Optional.of(new Finding(ID, node.span().file(), node.span().firstLine(), message));
  }

  private static SortedSet<String> named(CanonicalId requirement, Graph... graphs) {
    return Stream.of(graphs)
        .flatMap(graph -> graph.edges().stream())
        .filter(edge -> edge.kind() == EdgeKind.MENTIONS && edge.resolved())
        .filter(edge -> edge.from().equals(requirement))
        .filter(edge -> edge.to().local().orElse("").startsWith("code:"))
        .map(Edge::reference)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static Map<CanonicalId, Node> requirements(Graph graph) {
    return graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .collect(Collectors.toMap(Node::id, Function.identity(), (one, _) -> one, TreeMap::new));
  }

  private static String quoted(SortedSet<String> symbols) {
    return symbols.stream().map(each -> "`" + each + "`").collect(Collectors.joining(", "));
  }
}
