package dev.hodos.core.org.render;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Store;
import dev.hodos.core.page.Tokens;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Plans the stores: a business store a context, an infrastructure store a system. A store past the
 * flat index cap or the fan-out budget becomes two stores, never a second index level.
 */
public final class Stores {

  private static boolean isFact(NodeKind kind) {
    return switch (kind) {
      case ENTITY, FIELD, STATE, TRANSITION, OPERATION, MESSAGE, SCREEN, UI_STATE -> true;
      default -> false;
    };
  }

  private final Limits limits;
  private final CapabilityPlan capabilities;

  public Stores(Limits limits) {
    this.limits = limits;
    this.capabilities = new CapabilityPlan(limits);
  }

  public Planned plan(Graph graph) {
    Homes homes = new Homes(graph);
    Aggregates aggregates = new Aggregates(graph);
    Map<String, List<Fact>> homed = new TreeMap<>();
    Map<String, List<Fact>> named = new TreeMap<>();
    int unhomed = 0;
    for (Node node : graph.nodes()) {
      if (!isFact(node.kind())) {
        continue;
      }
      List<String> contexts = homes.contextsOf(node);
      if (contexts.isEmpty()) {
        unhomed++;
        continue;
      }
      Fact fact = Fact.of(node, aggregates.of(node));
      homed.computeIfAbsent(contexts.getFirst(), _ -> new ArrayList<>()).add(fact);
      contexts.stream()
          .skip(1)
          .forEach(other -> named.computeIfAbsent(other, _ -> new ArrayList<>()).add(fact));
    }
    List<StorePlan> stores = new ArrayList<>();
    homed.forEach((context, facts) ->
        stores.addAll(fitted(Slug.of(context), Store.BUSINESS, capabilities.plan(facts))));
    List<StorePlan> linked = linked(stores, named);
    List<StorePlan> all = new ArrayList<>(linked);
    all.addAll(infrastructure(graph));
    all.sort(Comparator.comparing(StorePlan::folder));
    return new Planned(all, unhomed);
  }

  private List<StorePlan> linked(List<StorePlan> stores, Map<String, List<Fact>> named) {
    Map<String, Capability.Link> homes = new HashMap<>();
    stores.forEach(store ->
        store
            .capabilities()
            .forEach(capability ->
                capability
                    .facts()
                    .forEach(fact ->
                        homes.put(
                            fact.id(),
                            new Capability.Link(fact.id(), store.folder(), capability.name())))));
    Map<String, List<Capability.Link>> links = new TreeMap<>();
    named.forEach((context, facts) ->
        facts.forEach(fact ->
            Optional.ofNullable(homes.get(fact.id()))
                .ifPresent(link ->
                    links.computeIfAbsent(Slug.of(context), _ -> new ArrayList<>()).add(link))));
    List<StorePlan> result = new ArrayList<>();
    stores.forEach(store ->
        result.add(
            withLinks(store, Optional.ofNullable(links.remove(origin(store))).orElse(List.of()))));
    links.forEach((context, found) ->
        result.add(new StorePlan(context, Store.BUSINESS, capabilities.named(found))));
    return result;
  }

  private static String origin(StorePlan store) {
    return store.name().replaceAll("-\\d+$", "");
  }

  private StorePlan withLinks(StorePlan store, List<Capability.Link> found) {
    if (found.isEmpty() || store.capabilities().isEmpty()) {
      return store;
    }
    List<Capability> caps = new ArrayList<>(store.capabilities());
    caps.addAll(capabilities.named(found));
    return new StorePlan(store.name(), store.kind(), caps);
  }

  private List<StorePlan> infrastructure(Graph graph) {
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
    return fitted(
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

  private List<StorePlan> fitted(String name, Store kind, List<Capability> caps) {
    List<Capability> sorted = caps.stream().sorted(Comparator.comparing(Capability::name)).toList();
    for (int parts = 1; ; parts++) {
      List<StorePlan> chunks = chunk(name, kind, sorted, parts);
      if (parts >= sorted.size() || chunks.stream().allMatch(this::fits)) {
        return chunks;
      }
    }
  }

  private static List<StorePlan> chunk(
      String name, Store kind, List<Capability> sorted, int parts) {
    int size = Math.ceilDiv(sorted.size(), parts);
    List<StorePlan> chunks = new ArrayList<>();
    for (int from = 0; from < sorted.size(); from += size) {
      List<Capability> held = sorted.subList(from, Math.min(from + size, sorted.size()));
      chunks.add(
          new StorePlan(chunks.isEmpty() ? name : name + "-" + (chunks.size() + 1), kind, held));
    }
    return chunks;
  }

  private boolean fits(StorePlan store) {
    return store.capabilities().size() <= limits.fanOut()
        && Tokens.of(StoreIndex.render(store)) <= limits.flatIndexTokens();
  }
}
