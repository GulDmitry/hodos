package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public final class Summary {

  private static final Pattern NORMATIVE = Pattern.compile("\\b(?:SHALL|MUST)\\b");

  private final int cap;

  public Summary(int cap) {
    this.cap = cap;
  }

  String of(String capability, String title, Prose prose) {
    return prefixed(capability)
        + prose.sentences().stream()
            .filter(sentence -> NORMATIVE.matcher(sentence.text()).find())
            .findFirst()
            .flatMap(this::cut)
            .orElse(title);
  }

  static String prefixed(String capability) {
    return capability.isEmpty() ? "" : capability + ": ";
  }

  Optional<String> cut(Prose sentence) {
    List<String> kept = new ArrayList<>();
    int length = -1;
    for (Prose.Word word : sentence.words()) {
      length += word.text().length() + 1;
      if (length > cap) {
        break;
      }
      kept.add(word.text());
    }
    return kept.isEmpty() ? Optional.empty() : Optional.of(String.join(" ", kept));
  }
}
