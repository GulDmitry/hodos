package dev.hodos.check;

import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.stream.Collectors;

final class PlainText {

  private PlainText() {}

  static String of(List<Inline> inlines) {
    return inlines.stream().map(PlainText::of).collect(Collectors.joining()).strip();
  }

  static String of(Row row) {
    return row.cells().stream()
        .map(Cell::inlines)
        .map(PlainText::of)
        .collect(Collectors.joining(" | "));
  }

  private static String of(Inline inline) {
    return switch (inline) {
      case Text text -> text.text();
      case Code code -> code.text();
      case Link link -> of(link.inlines());
      case null -> "";
    };
  }
}
