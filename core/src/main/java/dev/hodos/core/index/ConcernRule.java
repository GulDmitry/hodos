package dev.hodos.core.index;

import java.util.List;
import java.util.regex.Pattern;

public final class ConcernRule {

  private static final Pattern NEVER = Pattern.compile("(?!)");
  private static final Pattern CODE_NAME = Pattern.compile("`[A-Z][a-z0-9]+(?:[A-Z][a-z0-9]+)+`");

  private final Pattern ui;
  private final Pattern data;
  private final Pattern implementation;
  private final Pattern sourcePath;

  public ConcernRule(ConcernVocabulary vocabulary) {
    this.ui = words(vocabulary.ui());
    this.data = words(vocabulary.data());
    this.implementation = words(vocabulary.implementation());
    this.sourcePath =
        vocabulary.extensions().isEmpty()
            ? NEVER
            : Pattern.compile("`[^`\\s]+\\.(?:" + String.join("|", vocabulary.extensions()) + ")`");
  }

  public boolean business(String text) {
    return count(ui, text) + count(data, text) + implementation(text) == 0;
  }

  private int implementation(String text) {
    return count(implementation, text) + count(CODE_NAME, text) + count(sourcePath, text);
  }

  private static int count(Pattern pattern, String text) {
    return (int) pattern.matcher(text).results().count();
  }

  private static Pattern words(List<String> alternatives) {
    return alternatives.isEmpty()
        ? NEVER
        : Pattern.compile(
            "(?<![\\w-])(?:" + String.join("|", alternatives) + ")(?![\\w-])",
            Pattern.CASE_INSENSITIVE);
  }
}
