package dev.hodos.adapter.profile.node;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.List;

final class TestTableBuilder {

  static Table table(String file, int first, int last) {
    Span span = new Span(file, first, last);
    return new Table(new Row(List.of(), span), List.of(), span);
  }

  private TestTableBuilder() {}
}
