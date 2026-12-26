package dev.hodos.core.index;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public record Index(
    List<IndexNode> nodes,
    List<IndexEdge> edges,
    List<IndexTerm> terms,
    Postings postings,
    List<Route> routes,
    IndexMeta meta) {

  private static final Comparator<IndexEdge> EDGE_ORDER =
      Comparator.comparing(IndexEdge::from)
          .thenComparing(IndexEdge::kind)
          .thenComparing(IndexEdge::to)
          .thenComparing(IndexEdge::span)
          .thenComparing(IndexEdge::text)
          .thenComparing(IndexEdge::resolved);

  public Index where(Predicate<IndexNode> keep) {
    return new Index(
        nodes.stream().filter(keep).toList(), List.of(), List.of(), postings, List.of(), meta);
  }

  public Index {
    nodes = nodes.stream().sorted(Comparator.comparing(IndexNode::id)).toList();
    edges = edges.stream().sorted(EDGE_ORDER).toList();
    terms =
        terms.stream()
            .sorted(Comparator.comparing(IndexTerm::name).thenComparing(IndexTerm::node))
            .toList();
    routes =
        routes.stream()
            .sorted(Comparator.comparing(Route::glob).thenComparing(Route::capability))
            .distinct()
            .toList();
  }
}
