package dev.hodos.core.tree;

import java.util.List;
import java.util.stream.Collectors;

/** The text a reader sees in inlines: code as written, a link by its text, no markup. */
public final class Plain {

  private Plain() {}

  public static String text(List<Inline> inlines) {
    return inlines.stream().map(Plain::text).collect(Collectors.joining()).strip();
  }

  public static String text(Row row) {
    return row.cells().stream()
        .map(Cell::inlines)
        .map(Plain::text)
        .collect(Collectors.joining(" | "));
  }

  private static String text(Inline inline) {
    return switch (inline) {
      case Text text -> text.text().replace(Text.LINE_END, " ");
      case Code code -> code.text();
      case Link link -> text(link.inlines());
      case null -> "";
    };
  }
}
