package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries.Capture;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

final class SymfonyRoutes {

  private SymfonyRoutes() {}

  static void read(QueryRun run, List<Node> nodes) {
    List<RouteEntry> prefixes =
        run.hits("php", "symfony/class-routes").stream()
            .map(hit -> new RouteEntry(span(hit), Literals.text(RouteNodes.path(hit), Map.of())))
            .toList();
    Map<String, List<Hit>> byMethod = new LinkedHashMap<>();
    run.hits("php", "symfony/method-routes")
        .forEach(hit ->
            byMethod
                .computeIfAbsent(
                    span(hit).file() + ":" + span(hit).firstLine(), _ -> new ArrayList<>())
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
      Optional<RouteEntry> prefix = Within.innermost(prefixes, RouteEntry::span, span);
      boolean resolved =
          (path.isPresent() || !given) && prefix.map(each -> each.path().isPresent()).orElse(true);
      String full = Literals.joined(prefix.flatMap(RouteEntry::path).orElse(""), path.orElse(""));
      for (String verb : verbs.isEmpty() ? List.of("ANY") : verbs) {
        nodes.add(RouteNodes.operation(verb, full, span, resolved, "symfony"));
      }
    }
  }

  private static Span span(Hit hit) {
    return hit.match().first("decl").orElseThrow().span();
  }
}
