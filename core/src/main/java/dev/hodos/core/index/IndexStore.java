package dev.hodos.core.index;

import java.util.Optional;

/**
 * Where a tree's compiled index is kept. A tree with no index, or one this build cannot read, reads
 * as empty; writing the same index gives the same stored bytes wherever the tree lies.
 */
public interface IndexStore {

  Optional<Index> read();

  void write(Index index);
}
