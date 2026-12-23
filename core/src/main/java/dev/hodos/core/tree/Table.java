package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.List;

public record Table(Row head, List<Row> rows, Span span) implements Block {

  public Table {
    rows = List.copyOf(rows);
  }
}
