package dev.hodos.core.index;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** The requirements of one store of an organization tree, read from the whole index by range. */
final class StoreReads extends ForwardingIndexReads {

  private final IndexReads reads;
  private final String store;

  StoreReads(IndexReads reads, String store) {
    super(reads);
    this.reads = reads;
    this.store = store;
  }

  @Override
  public List<IndexNode> requirements(String afterId, int most) {
    return reads.requirements(store, afterId, most);
  }

  @Override
  public Optional<IndexStats> flatStats() {
    return reads
        .flatStats()
        .map(IndexStats::storeSums)
        .map(sums -> sums.get(store))
        .map(held ->
            new IndexStats(
                0,
                0,
                held.proseLengths(),
                held.fixedChars(),
                new TreeSet<>(Set.of(store)),
                new TreeMap<>(),
                ""));
  }
}
