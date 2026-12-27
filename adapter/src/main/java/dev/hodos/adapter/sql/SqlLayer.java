package dev.hodos.adapter.sql;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;

public final class SqlLayer implements LayerSource {

  public static final String ID = "migrations";

  private static final String LAYER = "schema";
  private static final Pattern AT_LINE = Pattern.compile("at line (\\d+)");

  private final Set<NodeKind> kinds;
  private final Graph facts;
  private final Set<String> tables;

  public SqlLayer(SortedMap<String, String> migrations) {
    Schema schema = new Schema(LAYER);
    List<Diagnostic> diagnostics = new ArrayList<>();
    migrations.entrySet().stream()
        .sorted(Map.Entry.comparingByKey(new MigrationOrder()))
        .forEach(migration -> read(migration.getKey(), migration.getValue(), schema, diagnostics));
    kinds = migrations.isEmpty() ? Set.of() : Set.of(NodeKind.FIELD);
    facts =
        new Graph(schema.fields().stream().map(FieldFact::node).toList(), List.of(), diagnostics);
    tables = schema.tables();
  }

  @Override
  public Set<NodeKind> kinds() {
    return kinds;
  }

  @Override
  public Graph facts() {
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return FieldFact.named(LAYER, tables, word);
  }

  private static void read(String file, String text, Schema schema, List<Diagnostic> diagnostics) {
    try {
      Lines lines = new Lines(file, text);
      CCJSqlParserUtil.parseStatements(text).forEach(statement -> schema.apply(statement, lines));
    } catch (JSQLParserException failure) {
      String message = String.valueOf(failure.getMessage()).lines().findFirst().orElse("");
      Matcher at = AT_LINE.matcher(message);
      int line = at.find() ? Integer.parseInt(at.group(1)) : 1;
      diagnostics.add(new Diagnostic("parse-error", message, List.of(new Span(file, line, line))));
    }
  }
}
