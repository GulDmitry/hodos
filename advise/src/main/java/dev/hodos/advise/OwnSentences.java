package dev.hodos.advise;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Prose;
import dev.hodos.core.tree.Sentences;
import dev.hodos.core.tree.Sentences.Sentence;
import dev.hodos.core.tree.Table;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class OwnSentences {

  private OwnSentences() {}

  static List<Sentence> of(SpecTree tree, List<Node> nodes, Node node) {
    Span span = node.span();
    Set<Integer> nested =
        nodes.stream()
            .map(Node::span)
            .filter(other -> Parts.within(other, span) && other.firstLine() > span.firstLine())
            .flatMap(other -> IntStream.rangeClosed(other.firstLine(), other.lastLine()).boxed())
            .collect(Collectors.toSet());
    return tree.document(span.file()).stream()
        .flatMap(document -> document.blocks().stream())
        .flatMap(OwnSentences::statements)
        .map(prose ->
            prose.stream()
                .filter(inline ->
                    Parts.within(inline.span(), span)
                        && !nested.contains(inline.span().firstLine()))
                .toList())
        .flatMap(prose -> Sentences.of(prose).stream())
        .toList();
  }

  // A heading names the node, no sentence to divide at; a row's statement is its cell of the most
  // words, its id, status and other short cells no sentences either.
  private static Stream<List<Inline>> statements(Block block) {
    if (block instanceof Heading) {
      return Stream.empty();
    }
    return block instanceof Table table
        ? table.rows().stream()
            .flatMap(row ->
                row.cells().stream()
                    .map(cell -> Prose.of(new Passage(cell.inlines(), cell.span())).toList())
                    .flatMap(List::stream)
                    .max(Comparator.comparingInt(OwnSentences::words))
                    .stream())
        : Prose.of(block);
  }

  private static int words(List<Inline> prose) {
    return Sentences.of(prose).stream().mapToInt(sentence -> sentence.words().size()).sum();
  }
}
