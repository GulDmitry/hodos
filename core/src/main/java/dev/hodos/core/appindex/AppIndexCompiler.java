package dev.hodos.core.appindex;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class AppIndexCompiler {

  private static final Pattern CODE = Pattern.compile("`([^`]+)`");
  private static final Set<NodeKind> BOUND = Set.of(NodeKind.OPERATION, NodeKind.UI_STATE);
  private static final List<String> CLAUSES = List.of("given", "when", "then");

  private final Effects effects;

  public AppIndexCompiler(Effects effects) {
    this.effects = effects;
  }

  public AppIndex compile(Graph graph) {
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream()
            .collect(Collectors.toMap(Node::id, Function.identity(), (a, b) -> a));
    return new AppIndex(
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .flatMap(requirement -> card(requirement, graph, nodes).stream())
            .toList());
  }

  private Optional<Card> card(Node requirement, Graph graph, Map<CanonicalId, Node> nodes) {
    List<Node> scenarios =
        graph.nodes().stream()
            .filter(
                node -> node.kind() == NodeKind.SCENARIO && inside(requirement.span(), node.span()))
            .sorted(Comparator.comparing(Node::span))
            .toList();
    List<Bound> bound =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.SPECIFIES && edge.resolved())
            .filter(edge -> edge.from().equals(requirement.id()))
            .sorted(Comparator.comparing(Edge::span))
            .flatMap(edge ->
                Optional.ofNullable(nodes.get(edge.to()))
                    .filter(node -> BOUND.contains(node.kind()))
                    .map(node ->
                        new Bound(
                            node,
                            scenarios.stream()
                                .filter(each -> inside(each.span(), edge.span()))
                                .findFirst()))
                    .stream())
            .toList();
    if (bound.isEmpty()) {
      return Optional.empty();
    }
    Map<String, Step> steps = new LinkedHashMap<>();
    bound.stream()
        .filter(
            each -> each.node().kind() == NodeKind.OPERATION || !operated(bound, each.scenario()))
        .forEach(each -> steps.putIfAbsent(each.node().id().value(), step(each, bound)));
    return Optional.of(
        new Card(
            requirement.id().value(),
            requirement.fields().getOrDefault("title", requirement.id().value()),
            scenarios.stream()
                .map(scenario -> scenario.fields().getOrDefault("given", ""))
                .filter(given -> !given.isBlank())
                .distinct()
                .toList(),
            List.copyOf(steps.values()),
            states(graph, scenarios)));
  }

  private Step step(Bound each, List<Bound> bound) {
    String when = each.scenario().map(scenario -> clause(scenario, "when")).orElse("");
    String then = each.scenario().map(scenario -> clause(scenario, "then")).orElse("");
    if (each.node().kind() == NodeKind.UI_STATE) {
      String route = route(each.node());
      return new Step(
          Binding.ROUTE,
          each.node().id().value(),
          route,
          Optional.empty(),
          Optional.empty(),
          effects.of(Binding.ROUTE, route),
          when,
          then);
    }
    String title = title(each.node());
    Optional<Node> screen =
        bound.stream()
            .filter(other -> other.scenario().equals(each.scenario()))
            .map(Bound::node)
            .filter(node -> node.kind() == NodeKind.UI_STATE)
            .findFirst()
            .filter(_ -> each.scenario().isPresent());
    return new Step(
        Binding.OPERATION,
        each.node().id().value(),
        title,
        screen.map(node -> node.id().value()),
        screen.map(AppIndexCompiler::route),
        effects.of(Binding.OPERATION, title),
        when,
        then);
  }

  private static List<String> states(Graph graph, List<Node> scenarios) {
    Set<String> named =
        scenarios.stream()
            .flatMap(scenario -> CLAUSES.stream().map(name -> clause(scenario, name)))
            .flatMap(clause -> CODE.matcher(clause).results().map(found -> found.group(1)))
            .collect(Collectors.toSet());
    return graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.STATE)
        .filter(node -> named.contains(node.fields().getOrDefault("title", "")))
        .map(node -> node.id().value())
        .sorted()
        .distinct()
        .toList();
  }

  private static boolean operated(List<Bound> bound, Optional<Node> scenario) {
    return scenario.isPresent()
        && bound.stream()
            .anyMatch(other ->
                other.scenario().equals(scenario) && other.node().kind() == NodeKind.OPERATION);
  }

  private static String clause(Node scenario, String name) {
    return scenario.fields().getOrDefault(name, "");
  }

  private static String route(Node state) {
    return Objects.requireNonNullElse(state.fields().get("route"), "");
  }

  private static String title(Node operation) {
    String local = operation.id().local().orElse("");
    return local.substring(local.indexOf(':') + 1);
  }

  private static boolean inside(Span outer, Span inner) {
    return outer.file().equals(inner.file())
        && outer.firstLine() <= inner.firstLine()
        && inner.lastLine() <= outer.lastLine();
  }

  private record Bound(Node node, Optional<Node> scenario) {}
}
