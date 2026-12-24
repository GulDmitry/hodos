package dev.hodos.nav;

import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Plain;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Pattern;

final class TaskText {

  private static final Pattern SENTENCE_END = Pattern.compile("(?<=[.!?])\\s+");
  private static final Pattern SPACES = Pattern.compile("\\s+");
  private static final Pattern BEFORE_MARK = Pattern.compile("\\s+(?=[,.;:!?])");
  private static final Pattern LOOSE = Pattern.compile("^[\\s,;:`'\"]+|(?<=\\s)[`'\"]{2}(?=\\s)");

  private TaskText() {}

  static Optional<String> of(DocumentTree proposal, Collection<String> cut) {
    return proposal.blocks().stream()
        .filter(Passage.class::isInstance)
        .map(block -> Plain.text(((Passage) block).inlines()))
        .filter(text -> !text.isBlank())
        .findFirst()
        .map(text -> SENTENCE_END.split(text, 2)[0])
        .map(sentence -> without(sentence, cut))
        .filter(task -> !task.isEmpty());
  }

  private static String without(String sentence, Collection<String> cut) {
    String task = sentence;
    for (String name :
        cut.stream().sorted(Comparator.comparingInt(String::length).reversed()).toList()) {
      task =
          Pattern.compile(Pattern.quote(name), Pattern.CASE_INSENSITIVE)
              .matcher(task)
              .replaceAll("");
    }
    task = LOOSE.matcher(task).replaceAll("");
    task = BEFORE_MARK.matcher(task).replaceAll("");
    return SPACES.matcher(task).replaceAll(" ").strip();
  }
}
