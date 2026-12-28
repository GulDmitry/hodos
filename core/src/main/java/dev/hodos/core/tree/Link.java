package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.List;

public record Link(String destination, List<Inline> inlines, Span span) implements Inline {

  public Link {
    inlines = List.copyOf(inlines);
  }
}
