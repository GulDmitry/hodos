package dev.hodos.core.graph;

import java.util.Comparator;

public record Edge(
    CanonicalId from, EdgeKind kind, CanonicalId to, Span span, String reference, String text)
    implements Comparable<Edge> {

  private static final Comparator<Edge> ORDER =
      Comparator.comparing(Edge::from)
          .thenComparing(Edge::kind)
          .thenComparing(Edge::to)
          .thenComparing(Edge::span)
          .thenComparing(Edge::reference)
          .thenComparing(Edge::text);

  @Override
  public int compareTo(Edge other) {
    return ORDER.compare(this, other);
  }
}
