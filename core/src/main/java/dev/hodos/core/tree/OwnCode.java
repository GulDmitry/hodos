package dev.hodos.core.tree;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

public final class OwnCode {

  private OwnCode() {}

  public static Stream<Code> of(
      Node node, List<Node> nodes, Function<String, Optional<DocumentTree>> documents) {
    Span span = node.span();
    List<Span> nested = nested(nodes, node);
    return documents.apply(span.file()).stream()
        .flatMap(Prose::of)
        .flatMap(List::stream)
        .flatMap(inline -> inline instanceof Code each ? Stream.of(each) : Stream.empty())
        .filter(each -> contains(span, each.span()))
        .filter(each -> nested.stream().noneMatch(inner -> contains(inner, each.span())));
  }

  private static List<Span> nested(List<Node> nodes, Node node) {
    Span outer = node.span();
    return nodes.stream()
        .filter(other -> !other.equals(node))
        .map(Node::span)
        .filter(span -> span.file().equals(outer.file()) && contains(outer, span))
        .toList();
  }

  private static boolean contains(Span outer, Span inner) {
    return outer.firstLine() <= inner.firstLine() && inner.lastLine() <= outer.lastLine();
  }
}
