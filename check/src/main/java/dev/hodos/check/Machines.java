package dev.hodos.check;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Machines {

  private static final String ENTITY = "entity";
  private static final String TITLE = "title";
  private static final Pattern BETWEEN_KINDS = Pattern.compile("[,\\s]+");

  private final List<Node> states;
  private final List<Node> transitions;

  Machines(List<Node> nodes) {
    states = ofKind(nodes, NodeKind.STATE);
    transitions = ofKind(nodes, NodeKind.TRANSITION);
  }

  static List<Node> ofKind(List<Node> nodes, NodeKind kind) {
    return nodes.stream().filter(node -> node.kind() == kind).toList();
  }

  static Stream<String> clauses(Node scenario) {
    return Stream.of("given", "when", "then").map(clause -> field(scenario, clause));
  }

  static String field(Node node, String name) {
    return node.fields().getOrDefault(name, "");
  }

  boolean declares(Named named) {
    return states.stream().map(Machines::of).anyMatch(named::equals);
  }

  Set<String> withoutTransitions() {
    Set<String> moving =
        transitions.stream()
            .map(transition -> field(transition, ENTITY).toLowerCase(Locale.ROOT))
            .collect(Collectors.toSet());
    Set<String> marked =
        states.stream()
            .filter(state -> marked(state, "initial") || marked(state, "terminal"))
            .map(state -> of(state).entity())
            .collect(Collectors.toSet());
    return states.stream()
        .map(state -> of(state).entity())
        .filter(entity -> !moving.contains(entity) && !marked.contains(entity))
        .collect(Collectors.toCollection(TreeSet::new));
  }

  Stream<Node> deadEnds() {
    return states.stream()
        .filter(state -> !marked(state, "terminal"))
        .filter(state -> outOf(field(state, ENTITY), field(state, TITLE)).findAny().isEmpty());
  }

  Stream<Node> unreachable() {
    Set<Named> reached = new HashSet<>();
    Deque<Named> next =
        states.stream()
            .filter(state -> marked(state, "initial"))
            .map(Machines::of)
            .collect(Collectors.toCollection(ArrayDeque::new));
    while (!next.isEmpty()) {
      Named state = next.pop();
      if (reached.add(state)) {
        outOf(state.entity(), state.state()).forEach(next::push);
      }
    }
    return states.stream().filter(state -> !reached.contains(of(state)));
  }

  private Stream<Named> outOf(String entity, String state) {
    return transitions.stream()
        .filter(transition ->
            field(transition, ENTITY).equalsIgnoreCase(entity)
                && field(transition, "from").equals(state))
        .map(transition -> new Named(entity, field(transition, "to")));
  }

  static Named of(Node state) {
    return new Named(field(state, ENTITY), field(state, TITLE));
  }

  private static boolean marked(Node state, String kind) {
    return Arrays.asList(BETWEEN_KINDS.split(field(state, "kind").toLowerCase(Locale.ROOT)))
        .contains(kind);
  }

  record Named(String entity, String state) {
    Named {
      entity = entity.toLowerCase(Locale.ROOT);
    }
  }
}
