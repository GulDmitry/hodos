package dev.hodos.core.graph;

import java.util.Comparator;

public record Span(String file, int firstLine, int lastLine) implements Comparable<Span> {

  private static final Comparator<Span> ORDER =
      Comparator.comparing(Span::file)
          .thenComparingInt(Span::firstLine)
          .thenComparingInt(Span::lastLine);

  @Override
  public int compareTo(Span other) {
    return ORDER.compare(this, other);
  }
}
