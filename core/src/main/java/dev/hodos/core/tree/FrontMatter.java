package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public record FrontMatter(SortedMap<String, List<String>> fields, Span span) implements Block {

  public FrontMatter {
    SortedMap<String, List<String>> copy = new TreeMap<>();
    fields.forEach((key, values) -> copy.put(key, List.copyOf(values)));
    fields = Collections.unmodifiableSortedMap(copy);
  }
}
