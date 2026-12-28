package dev.hodos.core.tree;

import java.util.List;
import java.util.stream.Stream;

public final class Prose {

  private Prose() {}

  public static Stream<List<Inline>> of(DocumentTree tree) {
    return written(tree).map(Prose::flat);
  }

  public static Stream<List<Inline>> of(Block block) {
    return written(block).map(Prose::flat);
  }

  public static Stream<Link> links(DocumentTree tree) {
    return written(tree).flatMap(List::stream).filter(Link.class::isInstance).map(Link.class::cast);
  }

  public static Stream<Text> texts(DocumentTree tree) {
    return of(tree).flatMap(List::stream).filter(Text.class::isInstance).map(Text.class::cast);
  }

  private static Stream<List<Inline>> written(DocumentTree tree) {
    return tree.blocks().stream().flatMap(Prose::written);
  }

  private static Stream<List<Inline>> written(Block block) {
    return switch (block) {
      case Passage passage -> Stream.of(passage.inlines());
      case Heading heading -> Stream.of(heading.inlines());
      case ListItem item -> item.blocks().stream().flatMap(Prose::written);
      case Table table ->
          Stream.concat(Stream.of(table.head()), table.rows().stream())
              .flatMap(row -> row.cells().stream())
              .map(Cell::inlines);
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
