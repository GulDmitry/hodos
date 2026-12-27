package dev.hodos.core.index;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public enum IndexShape {
  FULL,
  IDS,
  GROUPED,
  TERMS,
  CAPABILITY_PREFIX;

  public String label() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }

  boolean grouped() {
    return this == GROUPED;
  }

  String name(IndexNode node) {
    if (this != GROUPED) {
      return node.id();
    }
    String id = node.id();
    return id.substring(id.indexOf(':') + 1);
  }

  String heading(String capability) {
    return "## " + capability + "#requirement:\n";
  }

  String capability(IndexNode node) {
    int hash = node.id().indexOf('#');
    return hash < 0 ? "" : node.id().substring(0, hash);
  }

  Prose prose(IndexNode node) {
    String capability = capability(node);
    String prefix = Summary.prefixed(capability);
    String summary = node.summary();
    String bare = summary.startsWith(prefix) ? summary.substring(prefix.length()) : summary;
    return switch (this) {
      case IDS -> Prose.of("");
      case TERMS -> new Prose(other(Prose.of(bare), node.id()));
      case CAPABILITY_PREFIX -> Prose.of(prefix + bare);
      default -> Prose.of(bare);
    };
  }

  private static List<Prose.Word> other(Prose prose, String id) {
    Set<String> known = Set.copyOf(Words.of(id));
    return prose.words().stream()
        .filter(word -> word.text().contains("`") || !known.containsAll(Words.of(word.text())))
        .collect(Collectors.toList());
  }
}
