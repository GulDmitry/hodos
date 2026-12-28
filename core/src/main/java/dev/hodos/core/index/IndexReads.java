package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import java.util.List;
import java.util.Optional;

/**
 * The one way a verb reads an index: by key, never as a whole. Every list is in id order and a page
 * of it starts after a given id or at a given place.
 */
// A verb reads each table through one method; the count follows the tables.
@SuppressWarnings("PMD.TooManyMethods")
public interface IndexReads {

  Optional<IndexNode> node(String id);

  /** The edges that leave or reach a node, of one kind or any, from place {@code from}. */
  List<IndexEdge> edges(String id, Optional<EdgeKind> kind, int from, int most);

  PostingList postings(String word);

  /** The terms whose name or an alias holds the word. */
  List<IndexTerm> terms(String word);

  /** The routes whose glob starts with the prefix; every route for an empty one. */
  List<Route> routes(String pathPrefix);

  List<IndexNode> requirements(String afterId, int most);

  /**
   * The requirements whose file is in one store of an organization tree, after an id, in id order.
   */
  List<IndexNode> requirements(String store, String afterId, int most);

  List<IndexNode> capabilities(String afterId, int most);

  /** The nodes whose span is in one file, in id order. */
  List<IndexNode> fileNodes(String file);

  IndexStats stats();

  /** The sums the flat index of this view is cut by; none when the index holds none. */
  default Optional<IndexStats> flatStats() {
    return Optional.of(stats());
  }
}
