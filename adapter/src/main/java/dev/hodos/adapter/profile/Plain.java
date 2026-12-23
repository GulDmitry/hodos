package dev.hodos.adapter.profile;

import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.stream.Collectors;

public final class Plain {

  private Plain() {}

  public static String text(List<Inline> inlines) {
    return inlines.stream().map(Plain::text).collect(Collectors.joining()).strip();
  }

  private static String text(Inline inline) {
    return switch (inline) {
      case Text text -> text.text();
      case Code code -> code.text();
      case Link link -> text(link.inlines());
      case null -> "";
    };
  }
}
