package dev.hodos.proof;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

final class Anchors {

  private Anchors() {}

  static Optional<Set<String>> files(Graph graph, Node scenario) {
    Set<String> tests =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.TEST)
            .map(node -> node.span().file())
            .collect(Collectors.toSet());
    Map<String, Node> symbols =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.CODE_SYMBOL)
            .collect(Collectors.toMap(node -> node.id().value(), Function.identity()));
    return requirement(graph, scenario)
        .map(requirement ->
            graph.edges().stream()
                .filter(edge -> edge.kind() == EdgeKind.MENTIONS && edge.resolved())
                .filter(edge -> edge.from().equals(requirement.id()))
                .map(edge -> symbols.get(edge.to().value()))
                .filter(symbol -> symbol != null)
                .map(symbol -> symbol.span().file())
                .filter(file -> !tests.contains(file))
                .collect(Collectors.toSet()))
        .filter(files -> !files.isEmpty());
  }

  static Optional<Node> requirement(Graph graph, Node scenario) {
    Span inner = scenario.span();
    return graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .filter(node -> node.span().file().equals(inner.file()))
        .filter(node ->
            node.span().firstLine() <= inner.firstLine()
                && inner.lastLine() <= node.span().lastLine())
        .max(Comparator.comparingInt(node -> node.span().firstLine()));
  }

  static Set<String> tagged(Graph graph, Node scenario) {
    return graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.TESTS && edge.resolved())
        .filter(edge -> edge.to().equals(scenario.id()))
        .map(edge -> edge.from().value())
        .collect(Collectors.toSet());
  }

  static String lines(SpecTree tree, Span span) {
    return tree.text(span.file())
        .orElse("")
        .lines()
        .skip(span.firstLine() - 1L)
        .limit(span.lastLine() - span.firstLine() + 1L)
        .collect(Collectors.joining("\n"));
  }
}
