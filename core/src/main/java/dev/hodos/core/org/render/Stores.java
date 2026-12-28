package dev.hodos.core.org.render;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Store;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Plans the stores: a business store a context, an infrastructure store a system. A store past the
 * flat index cap or the fan-out budget becomes two stores, never a second index level.
 */
public final class Stores {

  private final CapabilityPlan capabilities;
  private final StoreFit fit;
  private final InfrastructureStores infrastructure;

  public Stores(Limits limits) {
    capabilities = new CapabilityPlan(limits);
    fit = new StoreFit(limits);
    infrastructure = new InfrastructureStores(fit);
  }

  private static boolean isFact(NodeKind kind) {
    return switch (kind) {
      case ENTITY, FIELD, STATE, TRANSITION, OPERATION, MESSAGE, SCREEN, UI_STATE -> true;
      default -> false;
    };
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
        stores.addAll(fit.fitted(Slug.of(context), Store.BUSINESS, capabilities.plan(facts))));
    List<StorePlan> linked = linked(stores, named);
    List<StorePlan> all = new ArrayList<>(linked);
    all.addAll(infrastructure.plan(graph));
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
}
