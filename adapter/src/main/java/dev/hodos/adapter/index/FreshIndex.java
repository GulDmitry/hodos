package dev.hodos.adapter.index;

import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexStore;
import dev.hodos.core.port.SpecTree;
import java.util.SortedMap;

public final class FreshIndex {

  private final IndexStore store;
  private final IndexCompiler compiler;
  private final String tool;

  public FreshIndex(IndexStore store, IndexCompiler compiler, String tool) {
    this.store = store;
    this.compiler = compiler;
    this.tool = tool;
  }

  public Index index(
      SpecTree tree,
      SortedMap<String, String> sources,
      String profile,
      String profileText,
      boolean rebuild) {
    IndexMeta now = IndexMeta.of(tool, profile, profileText, sources);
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
