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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

public final class DoctrineFacts implements LayerSource {

  public static final String LAYER = "doctrine";
  public static final String STORE = "store";

  private final Set<NodeKind> kinds;
  private final Graph facts;
  private final Set<String> tables = new TreeSet<>();

  public DoctrineFacts(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      List<Node> nodes = new ArrayList<>();
      List<Entity> entities = new ArrayList<>();
      Qualifier qualifier = Qualifier.of(run, "php");
      List<Hit> declared = new ArrayList<>(run.hits("php", "doctrine/entities"));
      declared.addAll(run.hits("php", "doctrine/annotated"));
      for (Hit hit : declared) {
        String simple = hit.match().first("class").orElseThrow().text();
        Span declaredAt = hit.match().first("decl").orElseThrow().span();
        if (entities.stream().anyMatch(each -> each.span().equals(declaredAt))) {
          continue;
        }
        Entity entity =
            new Entity(
                qualifier.of(hit.file(), simple),
                simple,
                hit.match().first("decl").orElseThrow().span());
        entities.add(entity);
        tables.add(entity.name().toLowerCase(Locale.ROOT));
        SortedMap<String, String> fields = new TreeMap<>();
        fields.put(STORE, store(hit));
        if (!entity.name().equals(simple)) {
          fields.put(FieldFact.DISPLAY, LAYER + ":" + simple);
        }
        nodes.add(
            new Node(
                CanonicalId.namespaced("", NodeKind.ENTITY.label(), LAYER + ":" + entity.name()),
                NodeKind.ENTITY,
                LAYER,
                entity.span(),
                fields));
      }
      Map<String, Map<String, String>> columns = columns(run);
      for (Hit hit : run.hits("php", "doctrine/fields")) {
        Span span = hit.match().first("decl").orElseThrow().span();
        Optional<Entity> owner = Within.innermost(entities, Entity::span, span);
        if (owner.isPresent()) {
          String field = hit.match().first("field").orElseThrow().text();
          Map<String, String> column =
              columns.getOrDefault(span.file() + ":" + span.firstLine(), Map.of());
          String type = hit.match().first("type").map(each -> each.text()).orElse("");
          String name = column.getOrDefault("name", field);
          nodes.add(
              new FieldFact(
                      LAYER,
                      owner.get().name(),
                      name,
                      family(type),
                      !"false".equals(column.get("nullable")),
                      span)
                  .node(shown(owner.get(), name)));
        }
      }
      merge(nodes, valueSets(run));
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

  private static String store(Hit hit) {
    return hit.match()
        .first("store")
        .map(each -> each.text())
        .orElseGet(() ->
            hit.match().first("doc").orElseThrow().text().contains("Document") ? "odm" : "orm")
        .toLowerCase(Locale.ROOT);
  }

  private static String shown(Entity owner, String column) {
    return owner.name().equals(owner.simple())
        ? ""
        : LAYER + ":" + (owner.simple() + "." + column).toLowerCase(Locale.ROOT);
  }

  private static void merge(List<Node> nodes, List<Node> sets) {
    for (Node set : sets) {
      int held = -1;
      for (int at = 0; at < nodes.size(); at++) {
        if (nodes.get(at).id().equals(set.id())) {
          held = at;
        }
      }
      if (held < 0) {
        nodes.add(set);
      } else {
        Node field = nodes.get(held);
        SortedMap<String, String> fields = new TreeMap<>(field.fields());
        fields.put(FieldFact.VALUES, set.fields().get(FieldFact.VALUES));
        nodes.set(held, new Node(field.id(), field.kind(), field.layer(), field.span(), fields));
      }
    }
  }

  private static Map<String, Map<String, String>> columns(QueryRun run) {
    Map<String, Map<String, String>> columns = new HashMap<>();
    for (Hit hit : run.hits("php", "doctrine/columns")) {
      Span span = hit.match().first("decl").orElseThrow().span();
      String value = hit.match().first("value").orElseThrow().text();
      columns
          .computeIfAbsent(span.file() + ":" + span.firstLine(), _ -> new TreeMap<>())
          .put(
              hit.match().first("key").orElseThrow().text(),
              Literals.text(value, Map.of()).orElse(value));
    }
    return columns;
  }

  private List<Node> valueSets(QueryRun run) {
    Qualifier qualifier = Qualifier.of(run, "php");
    Map<String, List<String>> sets = new LinkedHashMap<>();
    Map<String, Span> spans = new HashMap<>();
    for (Hit hit : run.hits("php", "php/enums")) {
      String name =
          qualifier.of(hit.file(), hit.match().first("enum").orElseThrow().text()) + ".value";
      sets.computeIfAbsent(name, _ -> new ArrayList<>())
          .add(hit.match().first("constant").orElseThrow().text());
      spans.put(name, hit.match().first("decl").orElseThrow().span());
    }
    for (Hit hit : run.hits("php", "php/constants")) {
      String constant = hit.match().first("name").orElseThrow().text();
      int cut = constant.indexOf('_');
      if (cut > 0) {
        String name =
            qualifier.of(hit.file(), hit.match().first("class").orElseThrow().text())
                + "."
                + constant.substring(0, cut);
        String value = hit.match().first("value").orElseThrow().text();
        sets.computeIfAbsent(name, _ -> new ArrayList<>())
            .add(Literals.text(value, Map.of()).orElse(value));
        spans.putIfAbsent(name, hit.match().first("name").orElseThrow().span());
      }
    }
    List<Node> nodes = new ArrayList<>();
    for (Map.Entry<String, List<String>> each : sets.entrySet()) {
      String name = each.getKey();
      if (each.getValue().size() > 1) {
        int dot = name.lastIndexOf('.');
        tables.add(name.substring(0, dot).toLowerCase(Locale.ROOT));
        nodes.add(
            new FieldFact(
                    LAYER,
                    name.substring(0, dot),
                    name.substring(dot + 1),
                    Optional.of(TypeFamily.TEXT),
                    false,
                    Objects.requireNonNull(spans.get(name)),
                    each.getValue())
                .node());
      }
    }
    return nodes;
  }

  private static Optional<TypeFamily> family(String type) {
    return switch (type) {
      case "string" -> Optional.of(TypeFamily.TEXT);
      case "int" -> Optional.of(TypeFamily.INTEGER);
      case "float" -> Optional.of(TypeFamily.DECIMAL);
      case "bool" -> Optional.of(TypeFamily.BOOLEAN);
      case null, default -> Optional.empty();
    };
  }

  private record Entity(String name, String simple, Span span) {}
}
