package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.List;

public record Passage(List<Inline> inlines, Span span) implements Block {

  public Passage {
    inlines = List.copyOf(inlines);
  }
}
