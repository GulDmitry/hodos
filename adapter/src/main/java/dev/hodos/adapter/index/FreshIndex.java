package dev.hodos.adapter.index;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexStore;

public final class FreshIndex {

  private final IndexStore store;
  private final IndexCompiler compiler;

  public FreshIndex(IndexStore store, IndexCompiler compiler) {
    this.store = store;
    this.compiler = compiler;
  }

  public Index index(DirectoryTree tree, String profile, String profileText, boolean rebuild) {
    IndexMeta now = IndexMeta.of(profile, profileText, tree.sources());
    return store
        .read()
        .filter(stored -> !rebuild && stored.meta().equals(now))
        .orElseGet(() -> {
          Index built = compiler.compile(tree, now);
          store.write(built);
          return built;
        });
  }
}
