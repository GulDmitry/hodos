package dev.hodos.core.index;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

public final class IndexCompiler {

  private final Summary summary;

  public IndexCompiler(Summary summary) {
    this.summary = summary;
  }

  public Index compile(SpecTree tree, IndexMeta meta) {
    Graph graph = tree.graph();
    Map<Span, String> anchors =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.SECTION)
            .collect(
                Collectors.toMap(
                    node -> heading(node.span()),
                    node -> node.id().local().orElse(""),
                    BinaryOperator.minBy(Comparator.<String>naturalOrder())));
    Map<String, List<Node>> files =
        graph.nodes().stream().collect(Collectors.groupingBy(node -> node.span().file()));
    return new Index(
        graph.nodes().stream()
            .filter(node -> node.kind() != NodeKind.SECTION)
            .map(node ->
                indexed(tree, node, anchors, files.getOrDefault(node.span().file(), List.of())))
            .toList(),
        graph.edges().stream()
            .map(edge ->
                new IndexEdge(
                    edge.from().value(),
                    edge.kind(),
                    edge.to().value(),
                    edge.span(),
                    edge.text(),
                    edge.resolved()))
            .toList(),
        meta);
  }

  private IndexNode indexed(
      SpecTree tree, Node node, Map<Span, String> anchors, List<Node> inFile) {
    return new IndexNode(
        node.id().value(),
        node.kind(),
        node.span(),
        node.kind() == NodeKind.DOCUMENT ? "" : anchors.getOrDefault(heading(node.span()), ""),
        Tokens.of(text(tree, node.span())),
        node.kind() == NodeKind.REQUIREMENT ? summarised(tree, node, inFile) : "",
        node.fields());
  }

  private String summarised(SpecTree tree, Node requirement, List<Node> inFile) {
    Span span = requirement.span();
    int last =
        inFile.stream()
            .map(Node::span)
            .filter(other -> other.firstLine() > span.firstLine())
            .mapToInt(other -> other.firstLine() - 1)
            .min()
            .orElse(span.lastLine());
    String capability =
        inFile.stream()
            .filter(node -> node.kind() == NodeKind.CAPABILITY)
            .map(node -> node.id().local().orElse(""))
            .map(local -> local.substring(local.indexOf(':') + 1))
            .findFirst()
            .orElseGet(() -> requirement.id().scope());
    String prose =
        tree.document(span.file())
            .map(document -> NodeProse.between(document, span.firstLine(), last))
            .orElse("");
    return summary.of(
        capability, requirement.fields().getOrDefault("title", requirement.id().value()), prose);
  }

  private static Span heading(Span span) {
    return new Span(span.file(), span.firstLine(), span.firstLine());
  }

  private static String text(SpecTree tree, Span span) {
    return tree.text(span.file()).stream()
        .flatMap(String::lines)
        .skip(span.firstLine() - 1L)
        .limit(span.lastLine() - span.firstLine() + 1L)
        .collect(Collectors.joining("\n"));
  }
}
