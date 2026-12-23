package dev.hodos.adapter.profile.select;

import dev.hodos.core.graph.Node;
import dev.hodos.core.profile.Column;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public final class RowSelect implements Select {

  @Override
  public Stream<Node> nodes(NodeRule rule, List<Placed> placed) {
    return placed.stream()
        .filter(each -> each.block() instanceof Table && each.under(rule.select().underHeading()))
        .flatMap(each -> rows(rule, (Table) each.block()));
  }

  private static Stream<Node> rows(NodeRule rule, Table table) {
    List<String> headers = cells(table.head());
    List<Column> column =
        rule.id().column().isEmpty() ? List.of(new Column.Position(1)) : rule.id().column();
    return Columns.index(column, headers).stream()
        .flatMap(at -> table.rows().stream().map(row -> row(rule, headers, at, row)))
        .flatMap(Optional::stream);
  }

  private static Optional<Node> row(NodeRule rule, List<String> headers, int at, Row row) {
    List<String> cells = cells(row);
    Map<String, String> fields = new HashMap<>();
    for (int i = 0; i < Math.min(headers.size(), cells.size()); i++) {
      fields.put(headers.get(i), cells.get(i));
    }
    for (FieldRule field : rule.fields()) {
      Columns.index(field.column(), headers)
          .filter(index -> index < cells.size())
          .ifPresent(index -> fields.put(field.field(), cells.get(index)));
    }
    String id = at < cells.size() ? cells.get(at) : "";
    return Nodes.identified(rule, row.span(), id, fields);
  }

  private static List<String> cells(Row row) {
    return row.cells().stream().map(cell -> Plain.text(cell.inlines())).toList();
  }
}
