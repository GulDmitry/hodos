package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.List;

public record Cell(List<Inline> inlines, Span span) {

  public Cell {
    inlines = List.copyOf(inlines);
  }
}
