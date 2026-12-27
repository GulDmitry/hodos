package dev.hodos.core.config;

import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public record Layers(
    SourceCode code,
    SortedMap<String, List<String>> globs,
    List<String> rules,
    List<String> locales,
    SortedMap<String, String> concepts) {

  public Layers {
    globs = Collections.unmodifiableSortedMap(new TreeMap<>(globs));
    rules = List.copyOf(rules);
    locales = List.copyOf(locales);
    concepts = Collections.unmodifiableSortedMap(new TreeMap<>(concepts));
  }

  public List<String> globs(String id) {
    return globs.getOrDefault(id, List.of());
  }
}
