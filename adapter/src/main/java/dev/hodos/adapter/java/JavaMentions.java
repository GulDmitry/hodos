package dev.hodos.adapter.java;

import com.google.re2j.Matcher;
import com.google.re2j.Pattern;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceMentions;
import dev.hodos.core.profile.MentionRule;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.function.Supplier;

public final class JavaMentions implements SourceMentions {

  private final Supplier<SortedMap<String, String>> texts;
  private final List<MentionRule> rules;
  private final DeclaredTypes declaredTypes;

  public JavaMentions(
      Supplier<SortedMap<String, String>> texts,
      List<MentionRule> rules,
      DeclaredTypes declaredTypes) {
    this.texts = texts;
    this.rules = List.copyOf(rules);
    this.declaredTypes = declaredTypes;
  }

  @Override
  public List<SourceMention> found() {
    if (rules.isEmpty()) {
      return List.of();
    }
    List<SourceMention> found = new ArrayList<>();
    for (Map.Entry<String, String> file : texts.get().entrySet()) {
      List<DeclaredType> types = declaredTypes.of(file.getKey(), file.getValue());
      for (MentionRule rule : rules) {
        Matcher match = Pattern.compile(rule.pattern()).matcher(file.getValue());
        while (match.find()) {
          int line = line(file.getValue(), match.start());
          found.add(
              new SourceMention(
                  Objects.requireNonNullElse(match.group("id"), match.group()),
                  rule.namespace(),
                  new Span(file.getKey(), line, line),
                  holder(types, line, file.getKey())));
        }
      }
    }
    return List.copyOf(found);
  }

  private static int line(String text, int offset) {
    return 1 + (int) text.substring(0, offset).chars().filter(c -> c == '\n').count();
  }

  private static String holder(List<DeclaredType> types, int line, String path) {
    return types.stream()
        .filter(type -> type.first() <= line && line <= type.last())
        .min(Comparator.comparingInt(type -> type.last() - type.first()))
        .or(() -> types.stream().min(Comparator.comparingInt(DeclaredType::first)))
        .map(DeclaredType::name)
        .orElseGet(() -> path.replaceFirst("^.*/", "").replaceFirst("\\.java$", ""));
  }
}
