package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.SourceQueries;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

public final class JpaFacts implements LayerSource {

  public static final String LAYER = "jpa";

  private final Set<NodeKind> kinds;
  private final Graph facts;
  private final Set<String> tables = new TreeSet<>();

  public JpaFacts(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      Constants constants = new Constants(run, "java");
      Map<String, List<String>> enums = enums(run);
      List<Node> nodes = new ArrayList<>();
      for (Map.Entry<String, List<String>> each : enums.entrySet()) {
        nodes.add(enumNode(run, each.getKey(), each.getValue()));
      }
      List<Entity> entities = entities(run);
      for (Entity entity : entities) {
        nodes.add(entityNode(entity));
      }
      nodes.addAll(fields(run, constants, entities, enums));
      kinds = nodes.isEmpty() ? Set.of() : Set.of(NodeKind.ENTITY, NodeKind.FIELD);
      facts = new Graph(nodes, List.of(), run.diagnostics());
    }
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

  private Node enumNode(QueryRun run, String name, List<String> values) {
    tables.add(name);
    return new FieldFact(
            LAYER, name, "value", Optional.of(TypeFamily.TEXT), false, enumSpan(run, name), values)
        .node();
  }

  private Node entityNode(Entity entity) {
    tables.add(entity.name().toLowerCase(java.util.Locale.ROOT));
    SortedMap<String, String> fields = new TreeMap<>();
    if (!entity.name().equals(entity.simple())) {
      fields.put(FieldFact.DISPLAY, LAYER + ":" + entity.simple());
    }
    return new Node(
        CanonicalId.namespaced("", NodeKind.ENTITY.label(), LAYER + ":" + entity.name()),
        NodeKind.ENTITY,
        LAYER,
        entity.span(),
        fields);
  }

  private static Map<String, List<String>> enums(QueryRun run) {
    Map<String, List<String>> enums = new LinkedHashMap<>();
    for (Hit hit : run.hits("java", "java/enums")) {
      enums
          .computeIfAbsent(hit.match().first("enum").orElseThrow().text(), _ -> new ArrayList<>())
          .add(hit.match().first("constant").orElseThrow().text());
    }
    return enums;
  }

  private static Span enumSpan(QueryRun run, String name) {
    return run.hits("java", "java/enums").stream()
        .filter(hit -> hit.match().first("enum").orElseThrow().text().equals(name))
        .map(hit -> hit.match().first("decl").orElseThrow().span())
        .findFirst()
        .orElseThrow();
  }

  private static List<Entity> entities(QueryRun run) {
    Qualifier qualifier = Qualifier.of(run, "java");
    return run.hits("java", "jpa/entities").stream()
        .map(hit ->
            new Entity(
                qualifier.of(hit.file(), hit.match().first("class").orElseThrow().text()),
                hit.match().first("class").orElseThrow().text(),
                hit.match().first("decl").orElseThrow().span()))
        .toList();
  }

  private static List<Node> fields(
      QueryRun run, Constants constants, List<Entity> entities, Map<String, List<String>> enums) {
    Map<String, Map<String, String>> columns = columns(run, constants);
    List<Node> nodes = new ArrayList<>();
    List<Declared> classes =
        run.hits("java", "jpa/classes").stream()
            .map(hit ->
                new Declared(
                    hit.match().first("class").orElseThrow().text(),
                    hit.match().first("decl").orElseThrow().span()))
            .toList();
    for (Hit hit : run.hits("java", "jpa/fields")) {
      Span span = hit.match().first("decl").orElseThrow().span();
      boolean isStatic =
          hit.match().first("modifiers").map(each -> each.text().contains("static")).orElse(false);
      Optional<Entity> owner = Within.innermost(entities, Entity::span, span);
      if (owner.isPresent() && !isStatic) {
        String field = hit.match().first("field").orElseThrow().text();
        String type = hit.match().first("type").orElseThrow().text();
        Map<String, String> column =
            columns.getOrDefault(hit.file() + ":" + span.firstLine(), Map.of());
        List<String> values = enums.getOrDefault(type, List.of());
        String nested = nested(owner.get(), classes, span);
        String name = column.getOrDefault("name", field);
        nodes.add(
            new FieldFact(
                    LAYER,
                    owner.get().name() + nested,
                    name,
                    values.isEmpty() ? family(type) : Optional.of(TypeFamily.TEXT),
                    !"false".equals(column.get("nullable")),
                    span,
                    values)
                .node(
                    owner.get().name().equals(owner.get().simple())
                        ? ""
                        : LAYER
                            + ":"
                            + (owner.get().simple() + nested + "." + name)
                                .toLowerCase(java.util.Locale.ROOT)));
      }
    }
    return nodes;
  }

  private static String nested(Entity entity, List<Declared> classes, Span field) {
    StringBuilder owner = new StringBuilder();
    classes.stream()
        .filter(each -> Within.contains(each.span(), field))
        .filter(each -> Within.contains(entity.span(), each.span()))
        .filter(each -> !each.span().equals(entity.span()))
        .sorted(Comparator.comparingInt((Declared each) -> each.span().firstLine()))
        .forEach(each -> owner.append('.').append(each.name()));
    return owner.toString();
  }

  private static Map<String, Map<String, String>> columns(QueryRun run, Constants constants) {
    Map<String, Map<String, String>> columns = new HashMap<>();
    for (Hit hit : run.hits("java", "jpa/columns")) {
      Span span = hit.match().first("decl").orElseThrow().span();
      String value = hit.match().first("value").orElseThrow().text();
      columns
          .computeIfAbsent(hit.file() + ":" + span.firstLine(), _ -> new TreeMap<>())
          .put(
              hit.match().first("key").orElseThrow().text(),
              Literals.text(value, constants.of(hit.file())).orElse(value));
    }
    return columns;
  }

  private static Optional<TypeFamily> family(String type) {
    return switch (type) {
      case "String", "char", "Character" -> Optional.of(TypeFamily.TEXT);
      case "int", "Integer", "long", "Long", "short", "Short", "BigInteger" ->
          Optional.of(TypeFamily.INTEGER);
      case "double", "Double", "float", "Float", "BigDecimal" -> Optional.of(TypeFamily.DECIMAL);
      case "boolean", "Boolean" -> Optional.of(TypeFamily.BOOLEAN);
      case "LocalDate", "LocalDateTime", "Instant", "Date", "ZonedDateTime", "OffsetDateTime" ->
          Optional.of(TypeFamily.TEMPORAL);
      case "byte[]" -> Optional.of(TypeFamily.BINARY);
      case "UUID" -> Optional.of(TypeFamily.UUID);
      case null, default -> Optional.empty();
    };
  }

  private record Entity(String name, String simple, Span span) {}

  private record Declared(String name, Span span) {}
}
