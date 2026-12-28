package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.List;

public record Heading(int level, List<Inline> inlines, Span span) implements Block {

  public Heading {
    inlines = List.copyOf(inlines);
  }
}
