package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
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

public final class SupersessionGate implements Gate {

  private static final String ID = "supersession";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.DECISION)) {
      return new GateResult(
          List.of(), List.of("the profile gives no decisions, so no supersession was checked"));
    }
    Graph graph = tree.graph();
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream()
            .collect(Collectors.toMap(Node::id, Function.identity(), (one, _) -> one));
    SortedMap<CanonicalId, SortedSet<CanonicalId>> successors = new TreeMap<>();
    graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.SUPERSEDES && edge.resolved())
        .forEach(
            edge -> successors.computeIfAbsent(edge.to(), _ -> new TreeSet<>()).add(edge.from()));
    return GateResult.of(
        Stream.concat(citations(graph, nodes, successors), cycles(nodes, successors))
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Stream<Finding> citations(
      Graph graph,
      Map<CanonicalId, Node> nodes,
      SortedMap<CanonicalId, SortedSet<CanonicalId>> successors) {
    List<Edge> mentions =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.MENTIONS && edge.resolved())
            .toList();
    Set<String> cited =
        mentions.stream().map(edge -> line(edge.span(), edge.to())).collect(Collectors.toSet());
    return mentions.stream()
        .filter(edge -> !edge.attributes().containsKey(Edge.DATED))
        .filter(edge ->
            successors.containsKey(edge.to())
                && successors.getOrDefault(edge.to(), new TreeSet<>()).stream()
                    .noneMatch(successor ->
                        inside(edge, successor, nodes)
                            || cited.contains(line(edge.span(), successor))))
        .map(edge -> citation(edge, successors.getOrDefault(edge.to(), new TreeSet<>())));
  }

  private static Finding citation(Edge edge, SortedSet<CanonicalId> successors) {
    return new Finding(
        ID,
        edge.span().file(),
        edge.span().firstLine(),
        "decision `"
            + name(edge.to())
            + "` cited from `"
            + edge.from().value()
            + "` is superseded by "
            + successors.stream()
                .map(successor -> "`" + name(successor) + "`")
                .collect(Collectors.joining(", ")));
  }

  private static String line(Span span, CanonicalId target) {
    return span.file() + ":" + span.firstLine() + ":" + target.value();
  }

  private static boolean inside(Edge mention, CanonicalId successor, Map<CanonicalId, Node> nodes) {
    Span inner = mention.span();
    return mention.from().equals(successor)
        || Optional.ofNullable(nodes.get(successor))
            .map(Node::span)
            .filter(span ->
                span.file().equals(inner.file())
                    && span.firstLine() <= inner.firstLine()
                    && inner.lastLine() <= span.lastLine())
            .isPresent();
  }

  private static Stream<Finding> cycles(
      Map<CanonicalId, Node> nodes, SortedMap<CanonicalId, SortedSet<CanonicalId>> successors) {
    SortedMap<CanonicalId, SortedSet<CanonicalId>> superseding = new TreeMap<>();
    successors.forEach((superseded, by) ->
        by.forEach(successor ->
            superseding.computeIfAbsent(successor, _ -> new TreeSet<>()).add(superseded)));
    Set<CanonicalId> done = new HashSet<>();
    Set<SortedSet<CanonicalId>> cycles = new LinkedHashSet<>();
    superseding
        .keySet()
        .forEach(start -> walk(start, superseding, new ArrayList<>(), done, cycles::add));
    return cycles.stream().map(cycle -> cycle(cycle, nodes));
  }

  private static Finding cycle(SortedSet<CanonicalId> cycle, Map<CanonicalId, Node> nodes) {
    Span span =
        Optional.ofNullable(nodes.get(cycle.first()))
            .map(Node::span)
            .orElse(new Span(cycle.first().scope(), 1, 1));
    return new Finding(
        ID,
        span.file(),
        span.firstLine(),
        "decisions "
            + cycle.stream().map(id -> "`" + name(id) + "`").collect(Collectors.joining(", "))
            + " supersede each other in a cycle");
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
