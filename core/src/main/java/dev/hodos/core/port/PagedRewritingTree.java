package dev.hodos.core.port;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.PageDeclarations;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * A rewriting tree over a {@link PagedTree} that stays paged: a page is the wrapped tree's page,
 * what {@link #besides} holds in that file and what {@link #onPage} adds to it. {@link #context()}
 * holds a digest of {@code besides}, so every page is compiled again when it changes.
 */
public abstract class PagedRewritingTree extends RewritingSpecTree implements PagedTree {

  private static final String ONCE = "";

  private final PagedTree paged;
  private final Map<String, Fragment> beside = new ConcurrentHashMap<>();
  private final Map<String, List<String>> listed = new ConcurrentHashMap<>();

  protected PagedRewritingTree(PagedTree tree) {
    super(tree);
    this.paged = tree;
  }

  /**
   * What the tree adds that no one page holds alone: the facts of layers and of code, read whole
   * and once; none by default.
   */
  protected Fragment besides() {
    return Fragment.EMPTY;
  }

  /** What the tree adds to one page, from that page's nodes alone; nothing by default. */
  protected Fragment onPage(List<Node> nodes) {
    return Fragment.EMPTY;
  }

  /** {@link #besides} as read once, for the subclass's own whole graph. */
  protected final Fragment kept() {
    return beside.computeIfAbsent(ONCE, _ -> besides());
  }

  @Override
  public final List<String> paths() {
    return listed.computeIfAbsent(
        "all",
        _ ->
            Stream.concat(wrapped().stream(), kept().files().stream())
                .distinct()
                .sorted()
                .toList());
  }

  @Override
  public final String context() {
    return paged.context() + "\n" + Sha256.of(kept().toString());
  }

  @Override
  public final PageDeclarations declared(String path) {
    return wraps(path) ? paged.declared(path) : PageDeclarations.NONE;
  }

  @Override
  public final SpecPage page(String path, Declarations declarations) {
    SpecPage base =
        wraps(path)
            ? paged.page(path, declarations)
            : new SpecPage(List.of(), List.of(), List.of());
    Fragment mine = kept().in(path);
    Fragment added = onPage(base.nodes());
    return new SpecPage(
        Stream.concat(base.nodes().stream(), mine.nodes().stream()).toList(),
        Stream.of(base.edges(), mine.edges(), added.edges()).flatMap(List::stream).toList(),
        Stream.concat(base.diagnostics().stream(), mine.diagnostics().stream()).toList());
  }

  private boolean wraps(String path) {
    return Collections.binarySearch(wrapped(), path) >= 0;
  }

  private List<String> wrapped() {
    return listed.computeIfAbsent("wrapped", _ -> paged.paths());
  }
}
