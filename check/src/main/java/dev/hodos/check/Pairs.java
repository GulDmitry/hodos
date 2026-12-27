package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class Pairs {

  private static final String DUPLICATES = "duplicates";
  private static final String OUTCOMES = "outcomes";
  private static final int SHARED = 2;

  private Pairs() {}

  static List<Pair> of(Graph graph, List<Finding> decided) {
    List<Owned> requirements =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .map(requirement -> owned(graph, requirement))
            .toList();
    List<Finding> deciding =
        decided.stream()
            .filter(finding -> DUPLICATES.equals(finding.gate()) || OUTCOMES.equals(finding.gate()))
            .toList();
    return IntStream.range(0, requirements.size())
        .boxed()
        .flatMap(first ->
            requirements.subList(first + 1, requirements.size()).stream()
                .map(second -> List.of(requirements.get(first), second)))
        .filter(pair -> shared(pair.getFirst(), pair.getLast()) >= SHARED)
        .filter(pair ->
            !decides(deciding, pair.getFirst(), pair.getLast())
                && !decides(deciding, pair.getLast(), pair.getFirst()))
        .map(pair -> new Pair(pair.getFirst().requirement(), pair.getLast().requirement()))
        .toList();
  }

  private static Owned owned(Graph graph, Node requirement) {
    Set<String> inner =
        graph.nodes().stream()
            .filter(node -> within(node.span(), requirement.span()))
            .map(node -> node.id().value())
            .collect(Collectors.toSet());
    Set<String> targets =
        graph.edges().stream()
            .filter(Edge::resolved)
            .filter(edge -> inner.contains(edge.from().value()))
            .map(edge -> edge.to().value())
            .filter(target -> !inner.contains(target))
            .collect(Collectors.toSet());
    return new Owned(requirement, inner, targets);
  }

  private static boolean within(Span inner, Span outer) {
    return inner.file().equals(outer.file())
        && inner.firstLine() >= outer.firstLine()
        && inner.lastLine() <= outer.lastLine();
  }

  private static int shared(Owned first, Owned second) {
    Set<String> both = new HashSet<>(first.targets());
    both.retainAll(second.targets());
    return both.size();
  }

  private static boolean decides(List<Finding> deciding, Owned at, Owned named) {
    return deciding.stream()
        .filter(finding -> finding.path().equals(at.requirement().span().file()))
        .filter(finding ->
            finding.line() >= at.requirement().span().firstLine()
                && finding.line() <= at.requirement().span().lastLine())
        .anyMatch(finding ->
            named.inner().stream().anyMatch(id -> finding.message().contains("`" + id + "`")));
  }

  record Pair(Node first, Node second) {}

  private record Owned(Node requirement, Set<String> inner, Set<String> targets) {}
}
