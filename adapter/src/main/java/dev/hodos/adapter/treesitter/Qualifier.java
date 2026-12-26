package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import java.util.HashMap;
import java.util.Map;

/**
 * Names a class by the package or namespace its file declares, the simple name where it has none.
 */
final class Qualifier {

  private final Map<String, String> scopes = new HashMap<>();

  private Qualifier() {}

  static Qualifier of(QueryRun run, String language) {
    Qualifier qualifier = new Qualifier();
    String query = language.equals("java") ? "java/package" : "php/namespace";
    String capture = language.equals("java") ? "package" : "namespace";
    if (language.equals("java") || language.equals("php")) {
      for (Hit hit : run.hits(language, query)) {
        qualifier.scopes.putIfAbsent(
            hit.file(), hit.match().first(capture).orElseThrow().text().replace('\\', '.'));
      }
    }
    return qualifier;
  }

  String of(String file, String simple) {
    String scope = scopes.get(file);
    return scope == null ? simple : scope + "." + simple;
  }
}
