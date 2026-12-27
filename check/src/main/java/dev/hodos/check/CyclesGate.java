package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CyclesGate implements TreeGate {

  private static final String ID = "cycles";
  private final Set<EdgeKind> backLinked = EnumSet.of(EdgeKind.LINKS, EdgeKind.MENTIONS);

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it follows edges from page to page to find a cycle";
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream()
            .collect(Collectors.toMap(Node::id, Function.identity(), (one, _) -> one));
    return GateResult.of(
        EnumSet.complementOf(EnumSet.copyOf(backLinked)).stream()
            .flatMap(kind -> cycles(graph, kind, nodes))
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Stream<Finding> cycles(Graph graph, EdgeKind kind, Map<CanonicalId, Node> nodes) {
    SortedMap<CanonicalId, SortedSet<CanonicalId>> next = new TreeMap<>();
    graph.edges().stream()
        .filter(edge -> edge.kind() == kind && edge.resolved())
        .forEach(edge -> next.computeIfAbsent(edge.from(), _ -> new TreeSet<>()).add(edge.to()));
    Set<SortedSet<CanonicalId>> cycles = new Components(next).cyclic();
    return cycles.stream()
        .map(cycle ->
            advisory(kind, cycle, nodes)
                ? finding(kind, cycle, nodes).asAdvisory()
                : finding(kind, cycle, nodes));
  }

  private static boolean advisory(
      EdgeKind kind, SortedSet<CanonicalId> cycle, Map<CanonicalId, Node> nodes) {
    return kind == EdgeKind.DEPENDS_ON
        && cycle.stream()
            .allMatch(id ->
                Optional.ofNullable(nodes.get(id))
                    .filter(node -> node.kind() == NodeKind.CONTAINER)
                    .isPresent());
  }

  private static Finding finding(
      EdgeKind kind, SortedSet<CanonicalId> cycle, Map<CanonicalId, Node> nodes) {
    Span span =
        Optional.ofNullable(nodes.get(cycle.first()))
            .map(Node::span)
            .orElse(new Span(cycle.first().scope(), 1, 1));
    return new Finding(
        ID,
        span.file(),
        span.firstLine(),
        "`"
            + kind.label()
            + "` edges form a cycle over "
            + cycle.stream().map(id -> "`" + name(id) + "`").collect(Collectors.joining(", ")));
  }

  private static String name(CanonicalId id) {
    String local = id.local().orElse(id.value());
    return local.substring(local.indexOf(':') + 1);
  }

  private static final class Components {

    private final SortedMap<CanonicalId, SortedSet<CanonicalId>> next;
    private final Map<CanonicalId, Integer> index = new HashMap<>();
    private final Map<CanonicalId, Integer> low = new HashMap<>();
    private final Deque<CanonicalId> stack = new ArrayDeque<>();
    private final Set<CanonicalId> onStack = new HashSet<>();
    private final Set<SortedSet<CanonicalId>> cyclic = new LinkedHashSet<>();

    Components(SortedMap<CanonicalId, SortedSet<CanonicalId>> next) {
      this.next = next;
    }

    Set<SortedSet<CanonicalId>> cyclic() {
      next.keySet().stream().filter(node -> !index.containsKey(node)).forEach(this::visit);
      return cyclic;
    }

    private void visit(CanonicalId node) {
      index.put(node, index.size());
      low.put(node, index.get(node));
      stack.push(node);
      onStack.add(node);
      for (CanonicalId target : next.getOrDefault(node, new TreeSet<>())) {
        if (index.containsKey(target)) {
          if (onStack.contains(target)) {
            low.merge(node, index.get(target), Math::min);
          }
        } else {
          visit(target);
          low.merge(node, low.get(target), Math::min);
        }
      }
      if (low.get(node).equals(index.get(node))) {
        SortedSet<CanonicalId> component = new TreeSet<>();
        CanonicalId member;
        do {
          member = stack.pop();
          onStack.remove(member);
          component.add(member);
        } while (!member.equals(node));
        if (component.size() > 1 || next.getOrDefault(node, new TreeSet<>()).contains(node)) {
          cyclic.add(component);
        }
      }
    }
  }
}
