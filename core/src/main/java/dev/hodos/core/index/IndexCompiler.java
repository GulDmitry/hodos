package dev.hodos.core.index;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.page.Tokens;
import dev.hodos.core.port.SpecTree;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class IndexCompiler {

  private static final String SUMMARY = "summary";
  private static final String GLOB = "glob:";
  private static final Pattern CODE = Pattern.compile("`([^`\\n]+)`");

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
    List<Node> kept =
        graph.nodes().stream().filter(node -> node.kind() != NodeKind.SECTION).toList();
    List<IndexNode> nodes =
        kept.stream()
            .map(node ->
                indexed(tree, node, anchors, files.getOrDefault(node.span().file(), List.of())))
            .toList();
    return new Index(
        nodes,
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
        kept.stream()
            .filter(node -> node.kind() == NodeKind.TERM)
            .map(IndexCompiler::term)
            .toList(),
        Postings.of(nodes.stream().map(node -> searched(tree, node, nodes)).toList()),
        routes(graph, kept),
        meta);
  }

  private static List<Route> routes(Graph graph, List<Node> kept) {
    Set<CanonicalId> capabilities =
        kept.stream()
            .filter(node -> node.kind() == NodeKind.CAPABILITY)
            .map(Node::id)
            .collect(Collectors.toSet());
    return graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.GOVERNS && capabilities.contains(edge.from()))
        .filter(edge -> edge.to().local().orElse("").startsWith(GLOB))
        .map(edge -> new Route(edge.reference(), edge.from().value()))
        .toList();
  }

  private static String name(Node capability) {
    String local = capability.id().local().orElse("");
    return local.substring(local.indexOf(':') + 1);
  }

  private IndexNode indexed(
      SpecTree tree, Node node, Map<Span, String> anchors, List<Node> inFile) {
    return new IndexNode(
        node.id().value(),
        node.kind(),
        node.span(),
        node.kind() == NodeKind.DOCUMENT ? "" : anchors.getOrDefault(heading(node.span()), ""),
        Tokens.of(text(tree, node.span())),
        summarised(tree, node, inFile),
        node.fields());
  }

  private String summarised(SpecTree tree, Node node, List<Node> inFile) {
    String given = node.fields().getOrDefault(SUMMARY, "");
    if (node.kind() != NodeKind.REQUIREMENT) {
      return summary.cut(Prose.of(given)).orElse("");
    }
    String capability =
        inFile.stream()
            .filter(other -> other.kind() == NodeKind.CAPABILITY)
            .map(IndexCompiler::name)
            .findFirst()
            .orElseGet(() -> node.id().scope());
    String title = node.fields().getOrDefault("title", node.id().value());
    if (!given.isEmpty()) {
      return Summary.prefixed(capability) + summary.cut(Prose.of(given)).orElse(title);
    }
    Span span = node.span();
    int last =
        inFile.stream()
            .map(Node::span)
            .filter(other -> other.firstLine() > span.firstLine())
            .mapToInt(other -> other.firstLine() - 1)
            .min()
            .orElse(span.lastLine());
    Prose prose =
        tree.document(span.file())
            .map(document -> NodeProse.between(document, span.firstLine(), last))
            .orElseGet(() -> Prose.of(""));
    return summary.of(capability, title, prose);
  }

  private static IndexTerm term(Node node) {
    return new IndexTerm(
        node.fields().getOrDefault("title", node.id().local().orElse(node.id().value())),
        Arrays.stream(node.fields().getOrDefault("aliases", "").split(","))
            .map(alias -> alias.replace("`", "").strip())
            .filter(alias -> !alias.isEmpty())
            .toList(),
        node.id().value());
  }

  private static Postings.Searched searched(SpecTree tree, IndexNode node, List<IndexNode> all) {
    Span span = node.span();
    List<Span> inner =
        all.stream()
            .map(IndexNode::span)
            .filter(other ->
                other.file().equals(span.file())
                    && !other.equals(span)
                    && other.firstLine() >= span.firstLine()
                    && other.lastLine() <= span.lastLine())
            .toList();
    List<String> lines = text(tree, span).lines().toList();
    String body =
        IntStream.range(0, lines.size())
            .filter(at ->
                inner.stream()
                    .noneMatch(other ->
                        other.firstLine() <= span.firstLine() + at
                            && span.firstLine() + at <= other.lastLine()))
            .mapToObj(lines::get)
            .collect(Collectors.joining("\n"));
    return new Postings.Searched(
        node.id(),
        node.title(),
        node.summary(),
        CODE.matcher(body).results().map(found -> found.group(1)).collect(Collectors.joining(" ")),
        body);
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
