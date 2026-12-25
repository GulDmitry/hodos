package dev.hodos.core.appindex;

import dev.hodos.core.index.Tokens;
import java.util.stream.Collectors;

public final class TaskLines {

  private static final int LINE_TOKENS = 100;
  private static final String SEPARATOR = " · ";

  private TaskLines() {}

  public static String render(AppIndex index) {
    return index.cards().stream().map(TaskLines::line).collect(Collectors.joining());
  }

  private static String line(Card card) {
    String tail = SEPARATOR + card.strongest().label();
    String title = card.title();
    while (Tokens.of(card.id() + SEPARATOR + title + tail) > LINE_TOKENS && !title.isEmpty()) {
      title = title.substring(0, title.length() - 1);
    }
    return card.id() + SEPARATOR + title + tail + "\n";
  }
}
