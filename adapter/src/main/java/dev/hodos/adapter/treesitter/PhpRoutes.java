package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.SourceQueries;
import dev.hodos.core.port.SourceQueries.Capture;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

public final class PhpRoutes implements LayerSource {

  public static final String LAYER = "php";

  private record Entry(Span span, Optional<String> path) {}

  private final Set<NodeKind> kinds;
  private final Graph facts;

  public PhpRoutes(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      List<Node> nodes = new ArrayList<>();
      attributes(run, nodes);
      nested(run, nodes);
      kinds = nodes.isEmpty() ? Set.of() : Set.of(NodeKind.OPERATION);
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
    CanonicalId operation = id(word);
    return facts.nodes().stream().map(Node::id).filter(operation::equals).findFirst();
  }

  private static void attributes(QueryRun run, List<Node> nodes) {
    List<Entry> prefixes =
        run.hits("php", "symfony/class-routes").stream()
            .map(hit -> new Entry(span(hit), Literals.text(path(hit), Map.of())))
            .toList();
    Map<String, List<Hit>> byMethod = new LinkedHashMap<>();
    run.hits("php", "symfony/method-routes")
        .forEach(hit ->
            byMethod
                .computeIfAbsent(
                    span(hit).file() + ":" + span(hit).firstLine(), k -> new ArrayList<>())
                .add(hit));
    for (List<Hit> group : byMethod.values()) {
      Span span = span(group.getFirst());
      Optional<String> path = Optional.empty();
      boolean given = false;
      List<String> verbs = new ArrayList<>();
      for (Hit hit : group) {
        Optional<Capture> literal = hit.match().first("path");
        if (literal.isPresent()) {
          given = true;
          path = Literals.text(literal.get().text(), Map.of());
        }
        hit.match()
            .all("method")
            .forEach(each ->
                verbs.add(
                    Literals.text(each.text(), Map.of()).orElse("").toUpperCase(Locale.ROOT)));
      }
      Optional<Entry> prefix = Within.innermost(prefixes, Entry::span, span);
      boolean resolved =
          (path.isPresent() || !given) && prefix.map(each -> each.path().isPresent()).orElse(true);
      String full = Literals.joined(prefix.flatMap(Entry::path).orElse(""), path.orElse(""));
      for (String verb : verbs.isEmpty() ? List.of("ANY") : verbs) {
        nodes.add(operation(verb, full, span, resolved, "symfony"));
      }
    }
  }

  private static void nested(QueryRun run, List<Node> nodes) {
    List<Entry> entries =
        run.hits("php", "laminas/routes").stream()
            .map(hit ->
                new Entry(
                    hit.match().first("entry").orElseThrow().span(),
                    Literals.text(path(hit), Map.of())))
            .toList();
    for (Entry entry : entries) {
      List<Entry> chain = new ArrayList<>();
      for (Entry each : entries) {
        if (Within.contains(each.span(), entry.span())) {
          chain.add(each);
        }
      }
      chain.sort(
          Comparator.comparingInt((Entry each) -> each.span().firstLine())
              .thenComparing(
                  Comparator.comparingInt((Entry each) -> each.span().lastLine()).reversed()));
      boolean resolved = chain.stream().allMatch(each -> each.path().isPresent());
      String full = "";
      for (Entry each : chain) {
        full = Literals.joined(full, each.path().orElse(""));
      }
      nodes.add(operation("ANY", full, entry.span(), resolved, "laminas"));
    }
  }

  private static Node operation(
      String verb, String path, Span span, boolean resolved, String framework) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("verb", verb);
    fields.put("path", path);
    fields.put("framework", framework);
    if (!resolved) {
      fields.put("unresolved", "true");
    }
    return new Node(id(verb + " " + path), NodeKind.OPERATION, LAYER, span, fields);
  }

  private static String path(Hit hit) {
    return hit.match().first("path").orElseThrow().text();
  }

  private static Span span(Hit hit) {
    return hit.match().first("decl").orElseThrow().span();
  }

  private static CanonicalId id(String word) {
    return CanonicalId.namespaced("", NodeKind.OPERATION.label(), LAYER + ":" + word);
  }
}
