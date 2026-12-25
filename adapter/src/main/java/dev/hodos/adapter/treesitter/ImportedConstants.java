package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class ImportedConstants {

  private final Map<String, Map<String, String>> objects = new HashMap<>();
  private final Map<String, String> imports = new HashMap<>();
  private final Map<String, String> sources;

  ImportedConstants(QueryRun run, Map<String, String> sources) {
    this.sources = sources;
    for (Hit hit : run.hits("typescript", "angular/constants")) {
      String key =
          hit.file()
              + ":"
              + hit.match().first("object").orElseThrow().text()
              + "."
              + hit.match().first("key").orElseThrow().text();
      Literals.text(hit.match().first("value").orElseThrow().text(), Map.of())
          .ifPresent(value ->
              objects.computeIfAbsent(hit.file(), file -> new HashMap<>()).put(key, value));
    }
    for (Hit hit : run.hits("typescript", "typescript/imports")) {
      String source =
          Literals.text(hit.match().first("source").orElseThrow().text(), Map.of()).orElse("");
      resolveFile(hit.file(), source)
          .ifPresent(target ->
              imports.put(
                  hit.file() + ":" + hit.match().first("name").orElseThrow().text(), target));
    }
  }

  Optional<String> resolve(String file, String expression) {
    int dot = expression.indexOf('.');
    if (dot < 0) {
      return Optional.empty();
    }
    String object = expression.substring(0, dot);
    String owner = imports.getOrDefault(file + ":" + object, file);
    return Optional.ofNullable(objects.getOrDefault(owner, Map.of()).get(owner + ":" + expression));
  }

  Optional<String> resolveFile(String from, String relative) {
    if (!relative.startsWith(".")) {
      return Optional.empty();
    }
    Path base = Path.of(from).getParent();
    Path target = (base == null ? Path.of(relative) : base.resolve(relative)).normalize();
    return Optional.of(target.toString().replace('\\', '/') + ".ts").filter(sources::containsKey);
  }
}
