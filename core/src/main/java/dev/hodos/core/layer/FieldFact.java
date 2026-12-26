package dev.hodos.core.layer;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record FieldFact(
    String layer,
    String table,
    String column,
    Optional<TypeFamily> family,
    boolean nullable,
    Span span,
    List<String> values) {

  public static final String TYPE = "type";
  public static final String NULLABLE = "nullable";
  public static final String VALUES = "values";
  public static final String DISPLAY = "display";
  private static final String NAMESPACE = NodeKind.FIELD.label() + ":";
  private static final Pattern WORD =
      Pattern.compile(
          "([A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)*)\\.([A-Za-z_][A-Za-z0-9_]*)");

  public FieldFact {
    table = table.toLowerCase(Locale.ROOT);
    column = column.toLowerCase(Locale.ROOT);
    values = List.copyOf(values);
  }

  public FieldFact(
      String layer,
      String table,
      String column,
      Optional<TypeFamily> family,
      boolean nullable,
      Span span) {
    this(layer, table, column, family, nullable, span, List.of());
  }

  public FieldFact nullable(boolean now) {
    return new FieldFact(layer, table, column, family, now, span, values);
  }

  public FieldFact holding(List<String> now) {
    return new FieldFact(layer, table, column, family, nullable, span, now);
  }

  public Node node() {
    return node("");
  }

  public Node node(String display) {
    SortedMap<String, String> fields = new TreeMap<>();
    if (!display.isEmpty()) {
      fields.put(DISPLAY, display);
    }
    family.ifPresent(each -> fields.put(TYPE, each.label()));
    fields.put(NULLABLE, Boolean.toString(nullable));
    if (!values.isEmpty()) {
      fields.put(VALUES, String.join("\n", values));
    }
    return new Node(id(layer, table + "." + column), NodeKind.FIELD, layer, span, fields);
  }

  public static List<String> valuesOf(Node node) {
    return Optional.ofNullable(node.fields().get(VALUES))
        .map(joined -> joined.lines().toList())
        .orElseGet(List::of);
  }

  public static Optional<CanonicalId> named(String layer, Set<String> tables, String word) {
    Matcher matcher = WORD.matcher(word);
    if (!matcher.matches()) {
      return Optional.empty();
    }
    String table = matcher.group(1).toLowerCase(Locale.ROOT);
    if (tables.contains(table)) {
      return Optional.of(id(layer, word));
    }
    List<String> qualified = tables.stream().filter(each -> each.endsWith("." + table)).toList();
    return qualified.size() == 1
        ? Optional.of(id(layer, qualified.getFirst() + "." + matcher.group(2)))
        : Optional.empty();
  }

  public static Optional<String> layer(CanonicalId id) {
    return id.local()
        .filter(local -> local.startsWith(NAMESPACE) && local.indexOf(':', NAMESPACE.length()) > 0)
        .map(local -> local.substring(NAMESPACE.length(), local.indexOf(':', NAMESPACE.length())));
  }

  public static Optional<String> word(CanonicalId id) {
    return layer(id)
        .map(layer -> id.local().orElseThrow().substring(NAMESPACE.length() + layer.length() + 1));
  }

  private static CanonicalId id(String layer, String word) {
    return CanonicalId.namespaced(
        "", NodeKind.FIELD.label(), layer + ":" + word.toLowerCase(Locale.ROOT));
  }
}
