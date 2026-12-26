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
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

public final class AngularFacts implements LayerSource {

  public static final String LAYER = "angular";

  private final Set<NodeKind> kinds;
  private final Graph facts;
  private final Set<String> tables = new TreeSet<>();

  public AngularFacts(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      ImportedConstants imported = new ImportedConstants(run, sources);
      List<Route> routes = routes(run, imported);
      List<Node> nodes = new ArrayList<>();
      for (Route route : routes) {
        screen(route, routes).ifPresent(nodes::add);
      }
      nodes.addAll(valueSets(run));
      kinds = nodes.isEmpty() ? Set.of() : Set.of(NodeKind.SCREEN, NodeKind.FIELD);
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

  private static List<Route> routes(QueryRun run, ImportedConstants imported) {
    Map<String, List<String>> guards = new HashMap<>();
    for (Hit hit : run.hits("typescript", "angular/guards")) {
      guards
          .computeIfAbsent(
              key(hit.file(), hit.match().first("route").orElseThrow().span()),
              _ -> new ArrayList<>())
          .add(hit.match().first("guard").orElseThrow().text());
    }
    Map<String, Set<String>> targets = new HashMap<>();
    for (Hit hit : run.hits("typescript", "angular/targets")) {
      targets
          .computeIfAbsent(
              key(hit.file(), hit.match().first("route").orElseThrow().span()),
              _ -> new TreeSet<>())
          .add(hit.match().first("key").orElseThrow().text());
    }
    Map<String, String> lazy = new HashMap<>();
    for (Hit hit : run.hits("typescript", "angular/lazy")) {
      String source =
          Literals.text(hit.match().first("source").orElseThrow().text(), Map.of()).orElse("");
      imported
          .resolveFile(hit.file(), source)
          .ifPresent(target ->
              lazy.put(key(hit.file(), hit.match().first("route").orElseThrow().span()), target));
    }
    List<Route> routes = new ArrayList<>();
    for (Hit hit : run.hits("typescript", "angular/routes")) {
      if (hit.file().endsWith(".spec.ts")) {
        continue;
      }
      Span span = hit.match().first("route").orElseThrow().span();
      String written = hit.match().first("path").orElseThrow().text();
      Optional<String> path =
          Literals.text(written, Map.of()).or(() -> imported.resolve(hit.file(), written));
      String key = key(hit.file(), span);
      routes.add(
          new Route(
              hit.file(),
              span,
              path,
              guards.getOrDefault(key, List.of()),
              Optional.ofNullable(lazy.get(key)),
              targets.getOrDefault(key, Set.of()).equals(Set.of("redirectTo"))));
    }
    return routes;
  }

  private static Optional<Node> screen(Route route, List<Route> routes) {
    List<Route> chain = new ArrayList<>();
    chain.add(route);
    Route current = route;
    while (true) {
      Optional<Route> parent = parent(current, routes);
      if (parent.isEmpty()) {
        break;
      }
      chain.addFirst(parent.get());
      current = parent.get();
    }
    String full = "";
    String enclosing = "";
    boolean resolved = true;
    List<String> guards = new ArrayList<>();
    for (Route each : chain) {
      resolved &= each.path().isPresent();
      enclosing = full;
      full = Literals.joined(full, each.path().orElse(""));
      guards.addAll(each.guards());
    }
    if (!resolved || route.redirectOnly() || (chain.size() > 1 && full.equals(enclosing))) {
      return Optional.empty();
    }
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("path", full);
    if (!guards.isEmpty()) {
      fields.put("guard", String.join(",", guards));
    }
    route.lazy().ifPresent(target -> fields.put("lazy", target));
    return Optional.of(
        new Node(
            CanonicalId.namespaced("", NodeKind.SCREEN.label(), LAYER + ":" + full),
            NodeKind.SCREEN,
            LAYER,
            route.span(),
            fields));
  }

  private static Optional<Route> parent(Route route, List<Route> routes) {
    Optional<Route> inside =
        routes.stream()
            .filter(each -> !each.equals(route))
            .filter(each ->
                each.file().equals(route.file()) && Within.contains(each.span(), route.span()))
            .filter(each -> !each.span().equals(route.span()))
            .min(Comparator.comparingInt(each -> each.span().lastLine() - each.span().firstLine()));
    return inside.isPresent()
        ? inside
        : routes.stream()
            .filter(each -> each.lazy().filter(route.file()::equals).isPresent())
            .findFirst();
  }

  private List<Node> valueSets(QueryRun run) {
    Map<String, List<String>> sets = new LinkedHashMap<>();
    Map<String, Span> spans = new HashMap<>();
    for (Hit hit : run.hits("typescript", "angular/enums")) {
      String name = hit.match().first("enum").orElseThrow().text();
      String value = hit.match().first("value").orElseThrow().text();
      sets.computeIfAbsent(name, _ -> new ArrayList<>())
          .add(Literals.text(value, Map.of()).orElse(value));
      spans.put(name, hit.match().first("decl").orElseThrow().span());
    }
    List<Node> nodes = new ArrayList<>();
    for (Map.Entry<String, List<String>> each : sets.entrySet()) {
      String name = each.getKey();
      tables.add(name.toLowerCase(Locale.ROOT));
      nodes.add(
          new FieldFact(
                  LAYER,
                  name,
                  "value",
                  Optional.of(TypeFamily.TEXT),
                  false,
                  Objects.requireNonNull(spans.get(name)),
                  each.getValue())
              .node());
    }
    return nodes;
  }

  private static String key(String file, Span span) {
    return file + ":" + span.firstLine() + "-" + span.lastLine();
  }

  private record Route(
      String file,
      Span span,
      Optional<String> path,
      List<String> guards,
      Optional<String> lazy,
      boolean redirectOnly) {}
}
