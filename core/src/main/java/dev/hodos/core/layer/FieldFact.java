package dev.hodos.core.layer;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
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
    Span span) {

  public static final String TYPE = "type";
  public static final String NULLABLE = "nullable";
  private static final String NAMESPACE = NodeKind.FIELD.label() + ":";
  private static final Pattern WORD =
      Pattern.compile("([A-Za-z_][A-Za-z0-9_]*)\\.([A-Za-z_][A-Za-z0-9_]*)");

  public FieldFact {
    table = table.toLowerCase(Locale.ROOT);
    column = column.toLowerCase(Locale.ROOT);
  }

  public FieldFact nullable(boolean now) {
    return new FieldFact(layer, table, column, family, now, span);
  }

  public Node node() {
    SortedMap<String, String> fields = new TreeMap<>();
    family.ifPresent(each -> fields.put(TYPE, each.label()));
    fields.put(NULLABLE, Boolean.toString(nullable));
    return new Node(id(layer, table + "." + column), NodeKind.FIELD, layer, span, fields);
  }

  public static Optional<CanonicalId> named(String layer, Set<String> tables, String word) {
    Matcher matcher = WORD.matcher(word);
    return matcher.matches() && tables.contains(matcher.group(1).toLowerCase(Locale.ROOT))
        ? Optional.of(id(layer, word))
        : Optional.empty();
  }

  public static Optional<String> layer(CanonicalId id) {
    return id.local()
        .filter(local -> local.startsWith(NAMESPACE) && local.indexOf(':', NAMESPACE.length()) > 0)
        .map(local -> local.substring(NAMESPACE.length(), local.indexOf(':', NAMESPACE.length())));
  }

  private static CanonicalId id(String layer, String word) {
    return CanonicalId.namespaced(
        "", NodeKind.FIELD.label(), layer + ":" + word.toLowerCase(Locale.ROOT));
  }
}
