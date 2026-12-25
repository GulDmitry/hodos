package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import java.util.HashMap;
import java.util.Map;

final class Constants {

  private final Map<String, Map<String, String>> byFile = new HashMap<>();

  Constants(QueryRun run, String language) {
    for (Hit hit : run.hits(language, language + "/constants")) {
      String name = hit.match().first("name").orElseThrow().text();
      String value = hit.match().first("value").orElseThrow().text();
      Literals.text(value, Map.of())
          .ifPresent(
              text -> byFile.computeIfAbsent(hit.file(), file -> new HashMap<>()).put(name, text));
    }
  }

  Map<String, String> of(String file) {
    return byFile.getOrDefault(file, Map.of());
  }
}
