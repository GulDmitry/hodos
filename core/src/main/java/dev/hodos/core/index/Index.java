package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

public record Index(
    List<IndexNode> nodes,
    List<IndexEdge> edges,
    List<IndexTerm> terms,
    Postings postings,
    List<Route> routes,
    IndexMeta meta)
    implements IndexReads {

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

  @Override
  public Optional<IndexNode> node(String id) {
    int low = 0;
    int high = nodes.size() - 1;
    int at = -1;
    while (low <= high && at < 0) {
      int middle = (low + high) >>> 1;
      int order = nodes.get(middle).id().compareTo(id);
      if (order == 0) {
        at = middle;
      } else if (order < 0) {
        low = middle + 1;
      } else {
        high = middle - 1;
      }
    }
    return at < 0 ? Optional.empty() : Optional.of(nodes.get(at));
  }

  @Override
  public List<IndexEdge> edges(String id, Optional<EdgeKind> kind, int from, int most) {
    return edges.stream()
        .filter(edge -> edge.from().equals(id) || edge.to().equals(id))
        .filter(edge -> kind.map(edge.kind()::equals).orElse(true))
        .skip(from)
        .limit(most)
        .toList();
  }

  @Override
  public PostingList postings(String word) {
    SortedMap<String, Integer> holding = postings.words().get(word);
    return holding == null
        ? MemoryPostingList.NONE
        : new MemoryPostingList(
            holding.entrySet().stream()
                .map(each ->
                    new Posting(
                        each.getKey(),
                        each.getValue(),
                        postings.lengths().getOrDefault(each.getKey(), 0)))
                .toList());
  }

  @Override
  public List<IndexTerm> terms(String word) {
    return terms.stream()
        .filter(term ->
            Stream.concat(Stream.of(term.name()), term.aliases().stream())
                .anyMatch(name -> Words.of(name).contains(word)))
        .toList();
  }

  @Override
  public List<Route> routes(String pathPrefix) {
    return routes.stream().filter(route -> route.glob().startsWith(pathPrefix)).toList();
  }

  @Override
  public List<IndexNode> requirements(String afterId, int most) {
    return of(NodeKind.REQUIREMENT, afterId, most);
  }

  @Override
  public List<IndexNode> requirements(String store, String afterId, int most) {
    return nodes.stream()
        .filter(node ->
            node.kind() == NodeKind.REQUIREMENT
                && node.id().compareTo(afterId) > 0
                && StoreFolders.of(node.span().file()).filter(store::equals).isPresent())
        .limit(most)
        .toList();
  }

  @Override
  public List<IndexNode> capabilities(String afterId, int most) {
    return of(NodeKind.CAPABILITY, afterId, most);
  }

  @Override
  public List<IndexNode> fileNodes(String file) {
    return nodes.stream().filter(node -> node.span().file().equals(file)).toList();
  }

  @Override
  public IndexStats stats() {
    FlatSums sums = new FlatSums();
    nodes.forEach(sums::add);
    return sums.stats(
        postings.lengths().size(),
        postings.lengths().values().stream().mapToLong(Integer::longValue).sum(),
        meta.hash());
  }

  private List<IndexNode> of(NodeKind kind, String afterId, int most) {
    return nodes.stream()
        .filter(node -> node.kind() == kind && node.id().compareTo(afterId) > 0)
        .limit(most)
        .toList();
  }
}
