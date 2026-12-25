package dev.hodos.adapter.treesitter;

import java.util.Map;
import java.util.Optional;

final class Literals {

  private Literals() {}

  static Optional<String> text(String source, Map<String, String> constants) {
    String trimmed = source.strip();
    if (trimmed.length() >= 2
        && isQuote(trimmed.charAt(0))
        && trimmed.charAt(trimmed.length() - 1) == trimmed.charAt(0)) {
      return Optional.of(trimmed.substring(1, trimmed.length() - 1));
    }
    return Optional.ofNullable(constants.get(trimmed));
  }

  static String joined(String prefix, String path) {
    String both = ("/" + prefix + "/" + path).replaceAll("/+", "/");
    return both.length() > 1 && both.endsWith("/") ? both.substring(0, both.length() - 1) : both;
  }

  private static boolean isQuote(char symbol) {
    return symbol == '"' || symbol == '\'';
  }
}
