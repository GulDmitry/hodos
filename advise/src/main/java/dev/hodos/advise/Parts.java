package dev.hodos.advise;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Heading;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

final class Parts {

  private Parts() {}

  // The parts are the outermost nodes inside the node, past any that holds all the others;
  // sections count only where no typed node stands.
  static List<Node> of(List<Node> nodes, Node whole) {
    List<Node> inside =
        nodes.stream()
            .filter(node -> !node.equals(whole) && within(node.span(), whole.span()))
            .toList();
    boolean typed = inside.stream().anyMatch(node -> node.kind() != NodeKind.SECTION);
    List<Node> candidates =
        inside.stream().filter(node -> !typed || node.kind() != NodeKind.SECTION).toList();
    List<Node> inner =
        candidates.stream()
            .filter(node ->
                candidates.stream()
                    .anyMatch(other -> !other.equals(node) && !within(other.span(), node.span())))
            .toList();
    return inner.stream()
        .filter(node ->
            inner.stream()
                .noneMatch(other -> !other.equals(node) && within(node.span(), other.span())))
        .sorted(Comparator.comparing(Node::span))
        .toList();
  }

  // Parts are sorted by span, so two share a line exactly when one starts before the last ends.
  static boolean apart(List<Node> parts) {
    return parts.size() > 1
        && IntStream.range(1, parts.size())
            .allMatch(
                each -> parts.get(each).span().firstLine() > parts.get(each - 1).span().lastLine());
  }

  static boolean headed(SpecTree tree, Node node) {
    return tree.document(node.span().file()).stream()
        .flatMap(document -> document.blocks().stream())
        .anyMatch(block ->
            block instanceof Heading heading
                && heading.span().firstLine() == node.span().firstLine());
  }

  static boolean within(Span inner, Span outer) {
    return inner.file().equals(outer.file())
        && inner.firstLine() >= outer.firstLine()
        && inner.lastLine() <= outer.lastLine();
  }
}
