package dev.hodos.core.page;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Capped {

  private static final String NEXT = "\ncontinuation: ";

  private final int cap;

  public Capped(int cap) {
    this.cap = cap;
  }

  public String part(String answer, Continuation asked) {
    return part(Lines.of(answer), asked);
  }

  /**
   * Fills one page from the lines after the asked place. A line is read only when it lies on the
   * page or is the first that does not fit: only its length tells where the page ends.
   */
  public String part(Lines lines, Continuation asked) {
    int budget = Tokens.chars(cap);
    List<String> keys = new ArrayList<>();
    List<String> texts = new ArrayList<>();
    int total = 0;
    int room = budget;
    Optional<Lines.Line> next = lines.after(asked.line());
    while (next.isPresent() && total <= room) {
      Lines.Line line = next.get();
      String text =
          keys.isEmpty()
              ? line.text().substring(Math.min(asked.place(), line.text().length()))
              : line.text();
      keys.add(line.key());
      texts.add(text);
      total += text.length();
      if (line.last() && total <= budget) {
        return String.join("", texts);
      }
      room = Math.max(1, budget - id(asked.at(line.key(), asked.place() + total)).length());
      next = total > room ? Optional.empty() : lines.after(line.key());
    }
    if (total <= room) {
      return String.join("", texts);
    }
    return overflow(keys, texts, room, asked);
  }

  private static String overflow(
      List<String> keys, List<String> texts, int room, Continuation asked) {
    int held = 0;
    int used = 0;
    while (held < texts.size() && used + texts.get(held).length() <= room) {
      used += texts.get(held).length();
      held++;
    }
    if (held > 0) {
      return String.join("", texts.subList(0, held)) + id(asked.at(keys.get(held - 1), 0));
    }
    String first = texts.getFirst();
    int cut = Math.min(room, first.length());
    int end = Character.isHighSurrogate(first.charAt(cut - 1)) ? cut - 1 : cut;
    end = end == 0 ? Math.min(first.length(), 2) : end;
    return first.substring(0, end) + id(asked.at(asked.line(), asked.place() + end));
  }

  public static boolean cut(String part) {
    int next = part.lastIndexOf(NEXT);
    return next >= 0 && part.endsWith("\n") && next == part.lastIndexOf('\n', part.length() - 2);
  }

  private static String id(Continuation at) {
    return NEXT + at.id() + "\n";
  }
}
