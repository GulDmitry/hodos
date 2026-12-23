package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

public record IndexNode(
    String id,
    NodeKind kind,
    Span span,
    String anchor,
    int tokens,
    String summary,
    SortedMap<String, String> fields) {

  public IndexNode {
    fields = Collections.unmodifiableSortedMap(new TreeMap<>(fields));
  }

  public String title() {
    return fields.getOrDefault("title", id);
  }
}
