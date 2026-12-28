package dev.hodos.adapter.profile.load;

import dev.hodos.core.profile.ScopeRule;

final class ScopeIds {

  private static final String CORPUS = "";
  private static final String ROOT = ".";
  private static final String FILE = "file";
  private static final String OF_FILE = "file(";

  private ScopeIds() {}

  static boolean applies(ScopeRule rule, String role) {
    return rule.from()
        .filter(from -> from.startsWith(OF_FILE))
        .map(from -> from.equals(OF_FILE + role + ")"))
        .orElse(true);
  }

  static String id(ScopeRule rule, String file) {
    return rule.from()
        .map(from -> from.startsWith(FILE) ? file : directory(file, rule))
        .orElse(CORPUS);
  }

  static String alias(String id) {
    return id.substring(id.lastIndexOf('/') + 1);
  }

  private static String directory(String file, ScopeRule rule) {
    String below =
        rule.under().stream()
            .filter(file::startsWith)
            .findFirst()
            .map(prefix -> file.substring(prefix.length()))
            .orElse(file);
    return below.contains("/") ? below.substring(0, below.indexOf('/')) : ROOT;
  }
}
