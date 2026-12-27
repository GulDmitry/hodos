package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

final class LaminasRoutes {

  private LaminasRoutes() {}

  static void read(QueryRun run, List<Node> nodes) {
    List<RouteEntry> entries =
        run.hits("php", "laminas/routes").stream()
            .map(hit ->
                new RouteEntry(
                    hit.match().first("entry").orElseThrow().span(),
                    Literals.text(RouteNodes.path(hit), Map.of())))
            .toList();
    Map<String, List<RouteEntry>> byFile = new LinkedHashMap<>();
    entries.forEach(
        entry -> byFile.computeIfAbsent(entry.span().file(), _ -> new ArrayList<>()).add(entry));
    List<Site> sites =
        run.hits("php", "laminas/includes").stream()
            .map(hit -> site(hit, byFile.getOrDefault(hit.file(), List.of())))
            .toList();
    Map<String, List<Head>> heads = new HashMap<>();
    for (RouteEntry entry : entries) {
      Head within = chain(entry, byFile.getOrDefault(entry.span().file(), List.of()));
      for (Head head : heads(entry.span().file(), sites, heads, new HashSet<>())) {
        nodes.add(
            RouteNodes.operation(
                "ANY",
                Literals.joined(head.path(), within.path()),
                entry.span(),
                head.resolved() && within.resolved(),
                "laminas"));
      }
    }
  }

  private static Site site(Hit hit, List<RouteEntry> sameFile) {
    Span span = hit.match().first("entry").orElseThrow().span();
    Head above = chain(new RouteEntry(span, Optional.of("")), sameFile);
    String file = hit.file();
    String target = hit.match().first("file").orElseThrow().text();
    String folder = file.contains("/") ? file.substring(0, file.lastIndexOf('/') + 1) : "";
    return new Site(file, folder + target, above.path(), above.resolved());
  }

  private static List<Head> heads(
      String file, List<Site> sites, Map<String, List<Head>> known, Set<String> visiting) {
    List<Head> held = known.get(file);
    if (held != null) {
      return held;
    }
    List<Head> found = visiting.add(file) ? above(file, sites, known, visiting) : new ArrayList<>();
    if (found.isEmpty()) {
      found.add(new Head("", true));
    }
    known.put(file, found);
    return found;
  }

  private static List<Head> above(
      String file, List<Site> sites, Map<String, List<Head>> known, Set<String> visiting) {
    List<Head> found = new ArrayList<>();
    for (Site site : sites) {
      if (site.target().equals(file)) {
        include(site, found, sites, known, visiting);
      }
    }
    visiting.remove(file);
    return found;
  }

  private static void include(
      Site site,
      List<Head> found,
      List<Site> sites,
      Map<String, List<Head>> known,
      Set<String> visiting) {
    for (Head above : heads(site.file(), sites, known, visiting)) {
      Head head =
          new Head(Literals.joined(above.path(), site.path()), above.resolved() && site.resolved());
      if (!found.contains(head)) {
        found.add(head);
      }
    }
  }

  private static Head chain(RouteEntry entry, List<RouteEntry> sameFile) {
    List<RouteEntry> chain = new ArrayList<>();
    for (RouteEntry each : sameFile) {
      if (Within.contains(each.span(), entry.span())) {
        chain.add(each);
      }
    }
    chain.sort(
        Comparator.comparingInt((RouteEntry each) -> each.span().firstLine())
            .thenComparing(
                Comparator.comparingInt((RouteEntry each) -> each.span().lastLine()).reversed()));
    boolean resolved = chain.stream().allMatch(each -> each.path().isPresent());
    String full = "";
    for (RouteEntry each : chain) {
      full = Literals.joined(full, each.path().orElse(""));
    }
    return new Head(full, resolved);
  }

  private record Site(String file, String target, String path, boolean resolved) {}

  private record Head(String path, boolean resolved) {}
}
