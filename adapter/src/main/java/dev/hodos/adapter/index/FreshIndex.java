package dev.hodos.adapter.index;

import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import java.util.SortedMap;

public final class FreshIndex {

  private final IndexFolder store;
  private final IndexCompiler compiler;
  private final Optional<PagedIndex> paged;
  private final String tool;

  public FreshIndex(IndexFolder store, IndexCompiler compiler, String tool) {
    this.store = store;
    this.compiler = compiler;
    this.paged = Optional.empty();
    this.tool = tool;
  }

  /** An index that keeps the segment of each page of a {@link PagedTree}. */
  public FreshIndex(IndexFolder store, PagedIndex paged, String tool) {
    this.store = store;
    this.compiler = paged.compiler();
    this.paged = Optional.of(paged);
    this.tool = tool;
  }

  /**
   * The reads of the tree's index: the stored folder when its hash is the one of {@code now}, else
   * the folder written anew, page by page when the tree is paged.
   */
  public IndexReads reads(SpecTree tree, IndexMeta now, boolean rebuild) {
    Optional<IndexReads> stored = stored(now, rebuild);
    if (stored.isPresent()) {
      return stored.get();
    }
    return store.locked(() -> writtenOrStored(tree, now, rebuild));
  }

  private IndexReads writtenOrStored(SpecTree tree, IndexMeta now, boolean rebuild) {
    Optional<IndexReads> written = stored(now, rebuild);
    if (written.isPresent()) {
      return written.get();
    }
    if (tree instanceof PagedTree pages && paged.isPresent()) {
      paged.get().write(pages, now, rebuild, store);
    } else {
      store.write(compiler.compile(tree, now));
    }
    return store.open().orElseThrow();
  }

  private Optional<IndexReads> stored(IndexMeta now, boolean rebuild) {
    return store.open().filter(reads -> !rebuild && reads.stats().hash().equals(now.hash()));
  }

  public Index index(
      SpecTree tree,
      SortedMap<String, String> sources,
      String profile,
      String profileText,
      boolean rebuild) {
    return fresh(tree, IndexMeta.of(tool, profile, profileText, sources), rebuild);
  }

  /**
   * The same, its sources named by their stamps: a source is opened only when its stamp differs.
   */
  public Index index(
      PagedTree tree, SourceStamps stamps, String profile, String profileText, boolean rebuild) {
    return fresh(
        tree,
        IndexMeta.hashed(
            tool,
            profile,
            profileText,
            stamps.hashes(tree.paths(), path -> tree.text(path).orElseThrow())),
        rebuild);
  }

  private Index fresh(SpecTree tree, IndexMeta now, boolean rebuild) {
    return store
        .read()
        .filter(stored -> !rebuild && stored.meta().equals(now))
        .orElseGet(() -> {
          Index built =
              tree instanceof PagedTree pages && paged.isPresent()
                  ? paged.get().build(pages, now, rebuild)
                  : compiler.compile(tree, now);
          store.write(built);
          return built;
        });
  }
}
