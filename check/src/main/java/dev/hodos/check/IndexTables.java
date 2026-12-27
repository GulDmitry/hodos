package dev.hodos.check;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/** Reads the capability index tables: the Purpose column, the capabilities a row links. */
final class IndexTables {

  private static final String PURPOSE = "Purpose";
  private static final int SHOWN_WORDS = 6;

  private IndexTables() {}

  static List<Table> tables(DocumentTree document) {
    return document.blocks().stream()
        .filter(Table.class::isInstance)
        .map(Table.class::cast)
        .filter(table -> column(table.head()).isPresent())
        .toList();
  }

  static Optional<Integer> column(Row head) {
    List<Cell> cells = head.cells();
    return IntStream.range(0, cells.size())
        .filter(column -> PURPOSE.equals(Plain.text(cells.get(column).inlines())))
        .boxed()
        .findFirst();
  }

  static List<Node> linked(Row row, List<Edge> links, List<Node> capabilities) {
    List<String> files =
        links.stream()
            .filter(edge -> edge.span().firstLine() >= row.span().firstLine())
            .filter(edge -> edge.span().firstLine() <= row.span().lastLine())
            .map(edge -> edge.to().scope())
            .toList();
    return capabilities.stream()
        .filter(capability -> files.contains(capability.span().file()))
        .toList();
  }

  static boolean drifted(Node capability, String written) {
    return Optional.ofNullable(capability.fields().get("purpose"))
        .filter(purpose -> !purpose.replace('\n', ' ').equals(written))
        .isPresent();
  }

  static String shown(Row row) {
    List<String> words = List.of(Plain.text(row).split("\\s+"));
    return words.size() <= SHOWN_WORDS
        ? String.join(" ", words)
        : String.join(" ", words.subList(0, SHOWN_WORDS)) + " …";
  }
}
