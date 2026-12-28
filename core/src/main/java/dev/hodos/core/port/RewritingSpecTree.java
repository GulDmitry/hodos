package dev.hodos.core.port;

import dev.hodos.core.graph.Graph;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A tree that changes the graph it wraps. It builds the changed graph once, and its pages and each
 * page come from that graph, where a forwarding tree would answer with the wrapped tree's own.
 */
public abstract class RewritingSpecTree extends ForwardingSpecTree {

  private static final String GRAPH = "graph";

  private final Map<String, Graph> kept = new ConcurrentHashMap<>();

  protected RewritingSpecTree(SpecTree tree) {
    super(tree);
  }

  /** The wrapped tree's graph as this tree changes it; the wrapped graph itself by default. */
  protected Graph rewritten() {
    return delegate().graph();
  }

  @Override
  public final Graph graph() {
    return kept.computeIfAbsent(GRAPH, _ -> rewritten());
  }

  @Override
  public final List<String> pages() {
    return SpecTree.pagesOf(graph());
  }

  @Override
  public final SpecPage page(String path) {
    return SpecPage.of(graph(), path);
  }
}
