package dev.hodos.adapter.index;

import dev.hodos.core.cache.Sha256;
import dev.hodos.core.graph.MemoryDeclarations;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.graph.WatchedDeclarations;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.MergedIndex;
import dev.hodos.core.index.Segment;
import dev.hodos.core.port.PagedTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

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
    List<String> paths = tree.paths();
    String context = Sha256.of(tree.context());
    SortedMap<String, SegmentsFolder.Kept> kept = new TreeMap<>();
    SortedMap<String, PageDeclarations> declared = new TreeMap<>();
    for (String path : paths) {
      Optional<SegmentsFolder.Kept> old =
          rebuild ? Optional.empty() : segments.read(meta.tool(), meta.profileHash(), path);
      boolean same =
          old.filter(each -> each.text().equals(meta.sources().get(path)))
              .filter(each -> each.context().equals(context))
              .isPresent();
      old.filter(_ -> same).ifPresent(each -> kept.put(path, each));
      declared.put(path, same ? old.orElseThrow().declared() : tree.declared(path));
    }
    MemoryDeclarations lookup = MemoryDeclarations.of(declared.values());
    List<Segment> built = new ArrayList<>();
    for (String path : paths) {
      SegmentsFolder.Kept old = kept.get(path);
      if (old != null && WatchedDeclarations.holds(lookup, old.asked())) {
        built.add(old.segment());
      } else {
        WatchedDeclarations watched = new WatchedDeclarations(lookup);
        Segment segment = compiler.segment(tree, path, watched);
        segments.write(
            meta.tool(),
            meta.profileHash(),
            path,
            new SegmentsFolder.Kept(
                meta.sources().getOrDefault(path, ""),
                context,
                declared.getOrDefault(path, PageDeclarations.NONE),
                watched.asked(),
                segment));
        built.add(segment);
      }
    }
    segments.retain(meta.tool(), meta.profileHash(), paths);
    return MergedIndex.of(built, meta);
  }
}
