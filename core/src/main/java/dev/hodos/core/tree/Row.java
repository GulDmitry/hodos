package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.List;

public record Row(List<Cell> cells, Span span) {

  public Row {
    cells = List.copyOf(cells);
  }
}
