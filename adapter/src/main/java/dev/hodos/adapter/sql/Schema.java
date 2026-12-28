package dev.hodos.adapter.sql;

import dev.hodos.core.layer.FieldFact;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.alter.Alter;
import net.sf.jsqlparser.statement.alter.AlterExpression;
import net.sf.jsqlparser.statement.create.table.ColumnDefinition;
import net.sf.jsqlparser.statement.create.table.CreateTable;
import net.sf.jsqlparser.statement.create.table.Index;
import net.sf.jsqlparser.statement.create.type.CreateType;
import net.sf.jsqlparser.statement.drop.Drop;

final class Schema {

  private final String layer;
  private final Map<String, Map<String, FieldFact>> tables = new LinkedHashMap<>();
  private final ValueSets valueSets = new ValueSets();

  Schema(String layer) {
    this.layer = layer;
  }

  void apply(Statement statement, Lines lines) {
    switch (statement) {
      case CreateTable create -> create(create, lines);
      case Alter alter -> alter(alter, lines);
      case CreateType type -> valueSets.declare(type);
      case Drop drop when "TABLE".equalsIgnoreCase(drop.getType()) ->
          tables.remove(name(drop.getName().getUnquotedName()));
      case null, default -> {}
    }
  }

  List<FieldFact> fields() {
    return tables.values().stream().map(Map::values).flatMap(Collection::stream).toList();
  }

  Set<String> tables() {
    return Set.copyOf(tables.keySet());
  }

  private void create(CreateTable create, Lines lines) {
    String table = name(create.getTable().getUnquotedName());
    int from = lines.of(create.getTable());
    List<String> keys =
        Optional.ofNullable(create.getIndexes()).orElse(List.of()).stream()
            .filter(index -> "PRIMARY KEY".equalsIgnoreCase(index.getType()))
            .map(Index::getColumnsNames)
            .flatMap(List::stream)
            .map(Schema::name)
            .toList();
    Map<String, FieldFact> columns = new LinkedHashMap<>();
    Optional.ofNullable(create.getColumnDefinitions()).orElse(List.of()).stream()
        .map(column -> fact(table, column, lines, from))
        .map(fact -> keys.contains(fact.column()) ? fact.nullable(false) : fact)
        .forEach(fact -> columns.put(fact.column(), fact));
    tables.put(table, columns);
  }

  private void alter(Alter alter, Lines lines) {
    String table = name(alter.getTable().getUnquotedName());
    Map<String, FieldFact> columns = tables.get(table);
    if (columns == null) {
      return;
    }
    int from = lines.of(alter.getTable());
    alter.getAlterExpressions().forEach(change -> change(change, columns, table, lines, from));
  }

  private void change(
      AlterExpression change, Map<String, FieldFact> columns, String table, Lines lines, int from) {
    List<AlterExpression.ColumnDataType> types =
        Optional.ofNullable(change.getColDataTypeList()).orElse(List.of());
    switch (change.getOperation()) {
      case ADD, MODIFY ->
          types.forEach(column ->
              columns.put(name(column.getColumnName()), fact(table, column, lines, from)));
      case DROP ->
          Optional.ofNullable(change.getColumnName()).map(Schema::name).ifPresent(columns::remove);
      case RENAME -> rename(columns, change.getColumnOldName(), change.getColumnName());
      case ALTER -> alterColumn(change, types, columns);
      case null, default -> {}
    }
  }

  private void alterColumn(
      AlterExpression change,
      List<AlterExpression.ColumnDataType> types,
      Map<String, FieldFact> columns) {
    types.forEach(column ->
        columns.computeIfPresent(
            name(column.getColumnName()), (_, fact) -> valueSets.typed(fact, column)));
    Optional.ofNullable(change.getColumnSetNotNullList()).orElse(List.of()).stream()
        .map(AlterExpression.ColumnSetNotNull::getColumnName)
        .forEach(
            column -> columns.computeIfPresent(name(column), (_, fact) -> fact.nullable(false)));
    Optional.ofNullable(change.getColumnDropNotNullList()).orElse(List.of()).stream()
        .map(AlterExpression.ColumnDropNotNull::getColumnName)
        .forEach(
            column -> columns.computeIfPresent(name(column), (_, fact) -> fact.nullable(true)));
  }

  private void rename(Map<String, FieldFact> columns, String old, String now) {
    if (old == null || now == null) {
      return;
    }
    FieldFact fact = columns.remove(name(old));
    if (fact != null) {
      FieldFact renamed =
          new FieldFact(
              layer,
              fact.table(),
              name(now),
              fact.family(),
              fact.nullable(),
              fact.span(),
              fact.values());
      columns.put(renamed.column(), renamed);
    }
  }

  private FieldFact fact(String table, ColumnDefinition column, Lines lines, int from) {
    String specs =
        String.join(" ", Optional.ofNullable(column.getColumnSpecs()).orElse(List.of()))
            .toUpperCase(Locale.ROOT);
    String name = name(column.getColumnName());
    return valueSets.typed(
        new FieldFact(
            layer,
            table,
            name,
            Optional.empty(),
            !specs.contains("NOT NULL") && !specs.contains("PRIMARY KEY"),
            lines.of(name, from)),
        column);
  }

  private static String name(String quoted) {
    return quoted.replaceAll("^[\"`\\[]|[\"`\\]]$", "").toLowerCase(Locale.ROOT);
  }
}
