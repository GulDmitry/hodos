package dev.hodos.check;

import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.FrontMatter;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Table;
import java.util.List;
import java.util.stream.Stream;

final class Prose {

  private Prose() {}

  static Stream<List<Inline>> of(DocumentTree tree) {
    return tree.blocks().stream().flatMap(Prose::of);
  }

  private static Stream<List<Inline>> of(Block block) {
    return switch (block) {
      case Passage passage -> Stream.of(flat(passage.inlines()));
      case Heading heading -> Stream.of(flat(heading.inlines()));
      case ListItem item -> item.blocks().stream().flatMap(Prose::of);
      case Table table ->
          Stream.concat(Stream.of(table.head()), table.rows().stream())
              .flatMap(row -> row.cells().stream())
              .map(Cell::inlines)
              .map(Prose::flat);
      case FencedBlock _, FrontMatter _ -> Stream.empty();
      case null -> Stream.empty();
    };
  }

  private static List<Inline> flat(List<Inline> inlines) {
    return inlines.stream()
        .flatMap(inline ->
            inline instanceof Link link ? flat(link.inlines()).stream() : Stream.of(inline))
        .toList();
  }
}
