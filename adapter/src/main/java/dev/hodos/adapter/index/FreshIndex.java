package dev.hodos.adapter.index;

import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexStore;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import java.util.SortedMap;

public final class FreshIndex {

  private final IndexStore store;
  private final IndexCompiler compiler;
  private final Optional<PagedIndex> paged;
  private final String tool;

  public FreshIndex(IndexStore store, IndexCompiler compiler, String tool) {
    this.store = store;
    this.compiler = compiler;
    this.paged = Optional.empty();
    this.tool = tool;
  }

  /** An index that keeps the segment of each page of a {@link PagedTree}. */
  public FreshIndex(IndexStore store, PagedIndex paged, String tool) {
    this.store = store;
    this.compiler = paged.compiler();
    this.paged = Optional.of(paged);
    this.tool = tool;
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
