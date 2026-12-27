package dev.hodos.core.org.render;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Store;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Plans one infrastructure store a system: its containers and what they depend on. */
final class InfrastructureStores {

  private final StoreFit fit;

  InfrastructureStores(StoreFit fit) {
    this.fit = fit;
  }

  List<StorePlan> plan(Graph graph) {
    Map<String, List<Fact>> systems = new TreeMap<>();
    Map<String, Node> containers = new HashMap<>();
    graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.CONTAINER)
        .forEach(node -> containers.put(node.id().value(), node));
    graph.edges().stream()
        .filter(
            edge -> edge.kind() == EdgeKind.PART_OF && containers.containsKey(edge.from().value()))
        .filter(edge -> edge.to().value().startsWith("#system:"))
        .forEach(edge ->
            Optional.ofNullable(containers.get(edge.from().value()))
                .ifPresent(node ->
                    systems
                        .computeIfAbsent(Homes.name(edge.to()), _ -> new ArrayList<>())
                        .add(container(node))));
    Map<String, String> reached = new HashMap<>();
    graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.OWNS && containers.containsKey(edge.to().value()))
        .forEach(edge -> reached.merge(edge.from().value(), edge.to().value(), (_, _) -> ""));
    List<StorePlan> stores = new ArrayList<>();
    systems.forEach((system, facts) ->
        stores.addAll(containerStores(system, facts, graph, containers.keySet(), reached)));
    return stores;
  }

  private List<StorePlan> containerStores(
      String system,
      List<Fact> facts,
      Graph graph,
      Set<String> containers,
      Map<String, String> reached) {
    Set<String> held = facts.stream().map(Fact::id).collect(Collectors.toSet());
    List<String> dependencies =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.DEPENDS_ON || edge.kind() == EdgeKind.CONSUMES)
            .filter(edge ->
                held.contains(reached.getOrDefault(edge.from().value(), edge.from().value())))
            .filter(edge ->
                containers.contains(reached.getOrDefault(edge.to().value(), edge.to().value())))
            .map(edge -> dependency(edge, reached))
            .distinct()
            .toList();
    return fit.fitted(
        Slug.of(system),
        Store.INFRASTRUCTURE,
        List.of(new Capability(Slug.of(system) + "-containers", facts, List.of(), dependencies)));
  }

  private static String dependency(Edge edge, Map<String, String> reached) {
    return "`"
        + reached.getOrDefault(edge.from().value(), edge.from().value())
        + (edge.kind() == EdgeKind.CONSUMES ? "` consumes `" : "` depends on `")
        + reached.getOrDefault(edge.to().value(), edge.to().value())
        + "`"
        + (edge.text().isBlank() ? "" : ": " + edge.text());
  }

  private static Fact container(Node node) {
    String technology = node.fields().getOrDefault("technology", "");
    String description = node.fields().getOrDefault(Fact.DESCRIPTION, "");
    return Fact.of(node, "")
        .withSummary(
            description.isBlank()
                ? technology
                : technology.isBlank() ? description : description + " (" + technology + ")");
  }
}
