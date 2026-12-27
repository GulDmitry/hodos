package dev.hodos.core.index;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** The index of a set of segments, held in memory; the sum is the same whatever the order. */
public final class MergedIndex {

  private static final String GLOB = "glob:";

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
    Set<String> capabilities =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.CAPABILITY)
            .map(IndexNode::id)
            .collect(Collectors.toSet());
    return edges.stream()
        .filter(edge -> edge.kind() == EdgeKind.GOVERNS && capabilities.contains(edge.from()))
        .flatMap(edge -> glob(edge.to()).map(glob -> new Route(glob, edge.from())).stream())
        .toList();
  }

  private static Optional<String> glob(String id) {
    return new CanonicalId(id)
        .local()
        .filter(local -> local.startsWith(GLOB))
        .map(local -> local.substring(GLOB.length()));
  }
}
