package dev.hodos.core.port;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;

/**
 * The graph a run reads, and what else the tree holds.
 *
 * <p>The graph holds one document node per page the tree reads, named by its path. Every path is
 * relative to the tree's root and uses {@code /}; one starting with {@code ../} names a file
 * outside it. {@link #kinds()} names every node kind the tree's format can give, whether or not
 * this tree holds one; a page's neutral tree and text are empty for a path that is no page.
 */
public interface SpecTree {

  Graph graph();

  /** The paths of the pages the graph holds, sorted. */
  default List<String> pages() {
    return graph().nodes().stream().map(node -> node.span().file()).distinct().sorted().toList();
  }

  /** One page's nodes, the edges written in it and its diagnostics; none of another page's. */
  default SpecPage page(String path) {
    Graph graph = graph();
    return new SpecPage(
        graph.nodes().stream().filter(node -> node.span().file().equals(path)).toList(),
        graph.edges().stream().filter(edge -> edge.span().file().equals(path)).toList(),
        graph.diagnostics().stream()
            .filter(diagnostic -> diagnostic.spans().getFirst().file().equals(path))
            .toList());
  }

  boolean holds(String path);

  Set<NodeKind> kinds();

  Optional<DocumentTree> document(String path);

  Optional<String> text(String path);

  /**
   * The name the format declares for a scope, keyed by the scope a canonical id carries; none by
   * default.
   */
  default SortedMap<String, String> aliases() {
    return Collections.emptySortedMap();
  }

  /** The comments a page's format hides from its reader, in page order; none by default. */
  default List<Comment> comments(String path) {
    return List.of();
  }
}
