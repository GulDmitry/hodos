package dev.hodos.core.index;

import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class SearchedNode {

  private static final Pattern CODE = Pattern.compile("`([^`\\n]+)`");

  private SearchedNode() {}

  static Postings.Searched of(SpecTree tree, IndexNode node, List<IndexNode> all) {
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

  static String text(SpecTree tree, Span span) {
    return tree.text(span.file()).stream()
        .flatMap(String::lines)
        .skip(span.firstLine() - 1L)
        .limit(span.lastLine() - span.firstLine() + 1L)
        .collect(Collectors.joining("\n"));
  }
}
