package dev.hodos.core.port;

import dev.hodos.core.graph.Graph;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A tree that changes the graph it wraps. It builds the changed graph once, and its pages and each
 * page come from that graph, where a forwarding tree would answer with the wrapped tree's own.
 */
public abstract class RewritingSpecTree extends ForwardingSpecTree {

  private @Nullable Graph kept;

  protected RewritingSpecTree(SpecTree tree) {
    super(tree);
  }

  /** The wrapped tree's graph as this tree changes it; the wrapped graph itself by default. */
  protected Graph rewritten() {
    return delegate().graph();
  }

  @Override
  public final synchronized Graph graph() {
    Graph built = kept;
    if (built == null) {
      built = rewritten();
      kept = built;
    }
    return built;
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
