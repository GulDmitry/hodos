package dev.hodos.core.page;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** The lines of an answer in key order, read one after another, never as a whole. */
@FunctionalInterface
public interface Lines {

  /** The first line whose key is after the given one; the empty key stands before every line. */
  Optional<Line> after(String key);

  default void forEach(Consumer<String> sink) {
    String key = "";
    Optional<Line> line = after(key);
    while (line.isPresent()) {
      sink.accept(line.get().text());
      key = line.get().key();
      line = after(key);
    }
  }

  static Lines of(String text) {
    List<String> lines = new ArrayList<>();
    int from = 0;
    while (from < text.length()) {
      int end = text.indexOf('\n', from) + 1;
      end = end == 0 ? text.length() : end;
      lines.add(text.substring(from, end));
      from = end;
    }
    return key -> {
      int at = key.isEmpty() ? 0 : Integer.parseInt(key) + 1;
      return at < lines.size()
          ? Optional.of(new Line(Integer.toString(at), lines.get(at), at == lines.size() - 1))
          : Optional.empty();
    };
  }

  /** A line, its key, and whether no line follows it. */
  record Line(String key, String text, boolean last) {}
}
