package dev.hodos.core.tree;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class OwnCode {

  private OwnCode() {}

  public static Map<String, List<Node>> byFile(List<Node> nodes) {
    return nodes.stream()
        .sorted(Comparator.comparingInt(node -> node.span().firstLine()))
        .collect(Collectors.groupingBy(node -> node.span().file()));
  }

  public static Stream<Code> of(
      Node node,
      Map<String, List<Node>> byFile,
      Function<String, Optional<DocumentTree>> documents) {
    Span span = node.span();
    List<Span> nested = nested(byFile.getOrDefault(span.file(), List.of()), node);
    return documents.apply(span.file()).stream()
        .flatMap(Prose::of)
        .flatMap(List::stream)
        .flatMap(inline -> inline instanceof Code each ? Stream.of(each) : Stream.empty())
        .filter(each -> contains(span, each.span()))
        .filter(each -> nested.stream().noneMatch(inner -> contains(inner, each.span())));
  }

  private static List<Span> nested(List<Node> sorted, Node node) {
    Span outer = node.span();
    int low = 0;
    int high = sorted.size();
    while (low < high) {
      int middle = (low + high) >>> 1;
      if (sorted.get(middle).span().firstLine() < outer.firstLine()) {
        low = middle + 1;
      } else {
        high = middle;
      }
    }
    return sorted.subList(low, sorted.size()).stream()
        .takeWhile(other -> other.span().firstLine() <= outer.lastLine())
        .filter(other -> !other.equals(node))
        .map(Node::span)
        .filter(span -> contains(outer, span))
        .toList();
  }

  private static boolean contains(Span outer, Span inner) {
    return outer.firstLine() <= inner.firstLine() && inner.lastLine() <= outer.lastLine();
  }
}
