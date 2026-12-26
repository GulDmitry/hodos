package dev.hodos.core.org.render;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The entity a fact belongs to: an entity is its own aggregate; any other fact names one in its
 * {@code entity} field, by an edge to it, or as the part of a field's name before its last dot. A
 * fact naming none has no aggregate.
 */
public final class Aggregates {

  static final String ENTITY = "entity";

  private final Map<String, String> entities = new HashMap<>();
  private final Map<String, Set<String>> adjacent = new HashMap<>();

  public Aggregates(Graph graph) {
    graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.ENTITY)
        .forEach(node -> entities.put(node.id().value(), shown(node)));
    graph.edges().forEach(this::link);
  }

  private void link(Edge edge) {
    if (entities.containsKey(edge.to().value())) {
      adjacent.computeIfAbsent(edge.from().value(), _ -> new TreeSet<>()).add(edge.to().value());
    }
    if (entities.containsKey(edge.from().value())) {
      adjacent.computeIfAbsent(edge.to().value(), _ -> new TreeSet<>()).add(edge.from().value());
    }
  }

  public String of(Node fact) {
    if (fact.kind() == NodeKind.ENTITY) {
      return shown(fact);
    }
    String named = fact.fields().get(ENTITY);
    if (named != null && !named.isBlank()) {
      return named;
    }
    if (fact.kind() == NodeKind.FIELD) {
      String name = shown(fact);
      int dot = name.lastIndexOf('.');
      if (dot > 0) {
        return name.substring(name.lastIndexOf(':', dot) + 1, dot);
      }
    }
    return adjacent.getOrDefault(fact.id().value(), Set.of()).stream()
        .findFirst()
        .map(entities::get)
        .orElse("");
  }

  private static String shown(Node node) {
    return node.fields().getOrDefault(FieldFact.DISPLAY, Homes.name(node.id()));
  }
}
