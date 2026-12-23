package dev.hodos.core.config;

import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public record SourceCode(
    List<String> sources,
    SortedMap<String, List<String>> governs,
    SortedMap<String, String> exempt) {

  public SourceCode {
    sources = List.copyOf(sources);
    SortedMap<String, List<String>> globs = new TreeMap<>();
    governs.forEach((capability, each) -> globs.put(capability, List.copyOf(each)));
    governs = Collections.unmodifiableSortedMap(globs);
    exempt = Collections.unmodifiableSortedMap(new TreeMap<>(exempt));
  }
}
