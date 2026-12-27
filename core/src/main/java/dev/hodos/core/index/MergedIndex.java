package dev.hodos.core.index;

import java.util.Collection;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

/** The index of a set of segments, held in memory; the sum is the same whatever the order. */
public final class MergedIndex {

  private MergedIndex() {}

  public static Index of(Collection<Segment> segments, IndexMeta meta) {
    List<IndexNode> nodes = segments.stream().flatMap(each -> each.nodes().stream()).toList();
    List<IndexEdge> edges = segments.stream().flatMap(each -> each.edges().stream()).toList();
    SortedMap<String, SortedMap<String, Integer>> words = new TreeMap<>();
    SortedMap<String, Integer> lengths = new TreeMap<>();
    segments.forEach(each -> {
      lengths.putAll(each.lengths());
      each.postings()
          .forEach((word, held) -> words.computeIfAbsent(word, _ -> new TreeMap<>()).putAll(held));
    });
    return new Index(
        nodes,
        edges,
        segments.stream().flatMap(each -> each.declarations().stream()).toList(),
        new Postings(words, lengths),
        routes(nodes, edges),
        meta);
  }

  private static List<Route> routes(List<IndexNode> nodes, List<IndexEdge> edges) {
    RouteCollector routes = new RouteCollector();
    routes.see(nodes, edges);
    return routes.routes();
  }
}
