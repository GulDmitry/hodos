package dev.hodos.core.graph;

import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

public record Node(
    CanonicalId id, NodeKind kind, String layer, Span span, SortedMap<String, String> fields) {

  public static final String ARCHIVED = "archived";
  public static final String KEY = "key";
  public static final String LOCALE = "locale";

  public Node {
    fields = Collections.unmodifiableSortedMap(new TreeMap<>(fields));
  }

  public Node(CanonicalId id, NodeKind kind, String layer, Span span) {
    this(id, kind, layer, span, Collections.emptySortedMap());
  }
}
