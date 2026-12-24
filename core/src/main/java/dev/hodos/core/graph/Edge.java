package dev.hodos.core.graph;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

public record Edge(
    CanonicalId from,
    EdgeKind kind,
    CanonicalId to,
    Span span,
    String reference,
    String text,
    boolean resolved,
    SortedMap<String, String> attributes)
    implements Comparable<Edge> {

  public static final String DATED = "dated";
  public static final String DECLARES = "declares";
  public static final String REMOVES = "removes";
  public static final String RENAMED_FROM = "renamed-from";

  private static final Comparator<Edge> ORDER =
      Comparator.comparing(Edge::from)
          .thenComparing(Edge::kind)
          .thenComparing(Edge::to)
          .thenComparing(Edge::span)
          .thenComparing(Edge::reference)
          .thenComparing(Edge::text)
          .thenComparing(Edge::resolved)
          .thenComparing(edge -> flat(edge.attributes()), Arrays::<String>compare);

  public Edge {
    attributes = Collections.unmodifiableSortedMap(new TreeMap<>(attributes));
  }

  public Edge(
      CanonicalId from, EdgeKind kind, CanonicalId to, Span span, String reference, String text) {
    this(from, kind, to, span, reference, text, true, Collections.emptySortedMap());
  }

  public Edge attributed(String name, String value) {
    SortedMap<String, String> now = new TreeMap<>(attributes);
    now.put(name, value);
    return new Edge(from, kind, to, span, reference, text, resolved, now);
  }

  public boolean declares() {
    return "true".equals(attributes.get(DECLARES));
  }

  @Override
  public int compareTo(Edge other) {
    return ORDER.compare(this, other);
  }

  private static String[] flat(SortedMap<String, String> attributes) {
    return attributes.entrySet().stream()
        .flatMap(entry -> Stream.of(entry.getKey(), entry.getValue()))
        .toArray(String[]::new);
  }
}
