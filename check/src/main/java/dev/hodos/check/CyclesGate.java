package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CyclesGate implements Gate {

  private static final String ID = "cycles";
  private final Set<EdgeKind> backLinked = EnumSet.of(EdgeKind.LINKS, EdgeKind.MENTIONS);

  @Override
  public String id() {
    return ID;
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
    Set<CanonicalId> done = new HashSet<>();
    Set<SortedSet<CanonicalId>> cycles = new LinkedHashSet<>();
    next.keySet().forEach(start -> walk(start, next, new ArrayList<>(), done, cycles::add));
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

  private static void walk(
      CanonicalId node,
      SortedMap<CanonicalId, SortedSet<CanonicalId>> next,
      List<CanonicalId> path,
      Set<CanonicalId> done,
      Consumer<SortedSet<CanonicalId>> cycle) {
    int seen = path.indexOf(node);
    if (seen >= 0) {
      cycle.accept(new TreeSet<>(path.subList(seen, path.size())));
      return;
    }
    if (!done.add(node)) {
      return;
    }
    path.add(node);
    next.getOrDefault(node, new TreeSet<>())
        .forEach(target -> walk(target, next, path, done, cycle));
    path.removeLast();
  }

  private static String name(CanonicalId id) {
    String local = id.local().orElse(id.value());
    return local.substring(local.indexOf(':') + 1);
  }
}
