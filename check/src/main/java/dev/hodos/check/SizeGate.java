package dev.hodos.check;

import dev.hodos.core.config.Budgets;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Prose;
import dev.hodos.core.tree.Sentences;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class SizeGate implements PageGate {

  private static final String ID = "size";
  private static final int SHOWN_WORDS = 6;

  private final Budgets budgets;

  public SizeGate(Budgets budgets) {
    this.budgets = budgets;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree, String path) {
    List<Node> nodes = tree.page(path).nodes();
    Stream<Finding> pages =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .filter(node -> node.span().lastLine() > budgets.pageLines())
            .map(node ->
                new Finding(
                    ID,
                    node.span().file(),
                    1,
                    over(
                        "page `" + node.span().file() + "`",
                        node.span().lastLine(),
                        "lines",
                        budgets.pageLines())));
    Map<String, List<Span>> spans =
        nodes.stream().map(Node::span).collect(Collectors.groupingBy(Span::file));
    Map<String, List<Node>> typed =
        nodes.stream().filter(SizeGate::isTyped).collect(Collectors.groupingBy(SizeGate::file));
    Stream<Finding> parts =
        nodes.stream()
            .filter(node -> node.kind() != NodeKind.DOCUMENT && node.kind() != NodeKind.CODE_SYMBOL)
            .flatMap(node ->
                part(
                    tree,
                    node,
                    spans.getOrDefault(file(node), List.of()),
                    typed.getOrDefault(file(node), List.of())));
    Stream<Finding> sentences =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .flatMap(_ -> tree.document(path).stream())
            .flatMap(this::sentences);
    return GateResult.of(
        Stream.of(pages, parts, sentences)
            .flatMap(each -> each)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static boolean isTyped(Node node) {
    return node.kind() != NodeKind.DOCUMENT
        && node.kind() != NodeKind.SECTION
        && node.kind() != NodeKind.CODE_SYMBOL;
  }

  private static String file(Node node) {
    return node.span().file();
  }

  // A node that is its page's one typed node, only blank lines after it, is the page: the page
  // budget measures it, else a page of one node would be held to a node's budget.
  private Stream<Finding> part(SpecTree tree, Node node, List<Span> spans, List<Node> typed) {
    Span span = node.span();
    Set<Integer> nested =
        spans.stream()
            .filter(other -> other.firstLine() > span.firstLine())
            .flatMap(other -> IntStream.rangeClosed(other.firstLine(), other.lastLine()).boxed())
            .collect(Collectors.toSet());
    List<String> lines = tree.text(span.file()).stream().flatMap(String::lines).toList();
    if (List.of(node).equals(typed)
        && lines.stream().skip(span.lastLine()).allMatch(String::isBlank)) {
      return Stream.empty();
    }
    int characters =
        IntStream.rangeClosed(span.firstLine(), Math.min(span.lastLine(), lines.size()))
            .filter(line -> !nested.contains(line))
            .map(line -> lines.get(line - 1).length())
            .sum();
    String subject =
        node.kind().name().toLowerCase(Locale.ROOT).replace('_', ' ')
            + " `"
            + node.id().value()
            + "`";
    return Stream.of(characters)
        .filter(measured -> measured > budgets.nodeChars())
        .map(measured ->
            new Finding(
                ID,
                node.span().file(),
                node.span().firstLine(),
                over(subject, measured, "characters", budgets.nodeChars())));
  }

  private Stream<Finding> sentences(DocumentTree document) {
    return Prose.of(document)
        .flatMap(prose -> Sentences.of(prose).stream())
        .filter(sentence -> sentence.words().size() > budgets.sentenceWords())
        .map(sentence ->
            new Finding(
                ID,
                document.file(),
                sentence.line(),
                over(
                    "sentence `" + opening(sentence.words()) + "`",
                    sentence.words().size(),
                    "words",
                    budgets.sentenceWords())));
  }

  private static String opening(List<String> words) {
    return words.stream().limit(SHOWN_WORDS).collect(Collectors.joining(" ")) + " …";
  }

  private static String over(String subject, int measured, String unit, int budget) {
    return subject + " holds " + measured + " " + unit + ", over its budget of " + budget;
  }
}
