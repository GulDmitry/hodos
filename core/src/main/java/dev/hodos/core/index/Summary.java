package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Summary {

  private static final char CODE = '`';
  private static final Pattern NORMATIVE = Pattern.compile("\\b(?:SHALL|MUST)\\b");

  private final int cap;
  private final Pattern words;

  public Summary(int cap) {
    this.cap = cap;
    words = Pattern.compile("^.{1," + cap + "}(?=\\s)");
  }

  public String of(String capability, String title, String prose) {
    return capability
        + ": "
        + sentences(prose).stream()
            .filter(sentence -> NORMATIVE.matcher(sentence).find())
            .findFirst()
            .flatMap(this::cut)
            .orElse(title);
  }

  private Optional<String> cut(String sentence) {
    if (sentence.length() <= cap) {
      return Optional.of(sentence);
    }
    Matcher border = words.matcher(sentence);
    return border.find() ? Optional.of(border.group().strip()) : Optional.empty();
  }

  private static List<String> sentences(String prose) {
    List<String> sentences = new ArrayList<>();
    boolean inCode = false;
    int start = 0;
    for (int at = 0; at < prose.length(); at++) {
      char written = prose.charAt(at);
      if (written == CODE) {
        inCode = !inCode;
      } else if (!inCode && ends(prose, at)) {
        sentences.add(prose.substring(start, at + 1).strip());
        start = at + 1;
      }
    }
    sentences.add(prose.substring(start).strip());
    return sentences;
  }

  private static boolean ends(String prose, int at) {
    return ".!?".indexOf(prose.charAt(at)) >= 0
        && (at + 1 == prose.length() || Character.isWhitespace(prose.charAt(at + 1)));
  }
}
