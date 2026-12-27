package dev.hodos.adapter.index;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.graph.MemoryDeclarations;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.graph.WatchedDeclarations;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.MergedIndex;
import dev.hodos.core.index.Route;
import dev.hodos.core.index.RouteCollector;
import dev.hodos.core.index.Segment;
import dev.hodos.core.port.PagedTree;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Builds an index page by page: a page whose text, tree context and answers of the declarations it
 * resolved against are the same keeps its segment, and every other page is read, resolved and
 * compiled again. The segments are then merged, so the index is the one a full build gives.
 */
public final class PagedIndex {

  private final IndexCompiler compiler;
  private final SegmentsFolder segments;

  public PagedIndex(IndexCompiler compiler, SegmentsFolder segments) {
    this.compiler = compiler;
    this.segments = segments;
  }

  IndexCompiler compiler() {
    return compiler;
  }

  /** The index of {@code tree}; with {@code rebuild}, every page is compiled again. */
  public Index build(PagedTree tree, IndexMeta meta, boolean rebuild) {
    Plan plan = plan(tree, meta, rebuild);
    List<Segment> built = segments(plan).toList();
    segments.retain(meta.tool(), meta.profileHash(), plan.paths());
    return MergedIndex.of(built, meta);
  }

  /**
   * Writes the index of {@code tree} into {@code folder} as the segments stream past: no page's
   * segment is held after its tables take it.
   */
  public void write(PagedTree tree, IndexMeta meta, boolean rebuild, IndexFolder folder) {
    Plan plan = plan(tree, meta, rebuild);
    RouteCollector routes = new RouteCollector();
    Iterator<Segment> seen = segments(plan).peek(routes::see).iterator();
    Iterator<Route> found = Stream.of(routes).flatMap(each -> each.routes().stream()).iterator();
    folder.write(seen, found, meta);
    segments.retain(meta.tool(), meta.profileHash(), plan.paths());
  }

  private Plan plan(PagedTree tree, IndexMeta meta, boolean rebuild) {
    List<String> paths = tree.paths();
    String context = Sha256.of(tree.context());
    Set<String> same = new HashSet<>();
    SortedMap<String, PageDeclarations> declared = new TreeMap<>();
    for (String path : paths) {
      Optional<SegmentsFolder.Kept> old =
          rebuild ? Optional.empty() : segments.read(meta.tool(), meta.profileHash(), path);
      boolean unchanged =
          old.filter(each -> each.text().equals(meta.sources().get(path)))
              .filter(each -> each.context().equals(context))
              .isPresent();
      if (unchanged) {
        same.add(path);
      }
      declared.put(path, unchanged ? old.orElseThrow().declared() : tree.declared(path));
    }
    return new Plan(
        tree, meta, paths, context, same, declared, MemoryDeclarations.of(declared.values()));
  }

  private Stream<Segment> segments(Plan plan) {
    return plan.paths().stream().map(path -> segment(plan, path));
  }

  private Segment segment(Plan plan, String path) {
    IndexMeta meta = plan.meta();
    Optional<SegmentsFolder.Kept> old =
        plan.same().contains(path)
            ? segments.read(meta.tool(), meta.profileHash(), path)
            : Optional.empty();
    if (old.isPresent() && WatchedDeclarations.holds(plan.lookup(), old.get().asked())) {
      return old.get().segment();
    }
    WatchedDeclarations watched = new WatchedDeclarations(plan.lookup());
    Segment segment = compiler.segment(plan.tree(), path, watched);
    segments.write(
        meta.tool(),
        meta.profileHash(),
        path,
        new SegmentsFolder.Kept(
            meta.sources().getOrDefault(path, ""),
            plan.context(),
            plan.declared().getOrDefault(path, PageDeclarations.NONE),
            watched.asked(),
            segment));
    return segment;
  }

  private record Plan(
      PagedTree tree,
      IndexMeta meta,
      List<String> paths,
      String context,
      Set<String> same,
      SortedMap<String, PageDeclarations> declared,
      MemoryDeclarations lookup) {}
}
