package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The sums of an index the flat index is cut by, gathered node by node while the index is built.
 */
public final class FlatSums {

  private final SortedMap<Integer, Integer> prose = new TreeMap<>();
  private final NavigableSet<String> stores = new TreeSet<>();
  private final SortedMap<String, SortedMap<Integer, Integer>> storeProse = new TreeMap<>();
  private final SortedMap<String, Long> storeFixed = new TreeMap<>();
  private long fixed;

  public void add(IndexNode node) {
    Optional<String> store = StoreFolders.of(node.span().file());
    store.ifPresent(stores::add);
    if (node.kind() == NodeKind.REQUIREMENT) {
      int line = IndexShape.FULL.name(node).length() + FlatIndex.LINE_MARKS;
      int length = IndexShape.FULL.prose(node).text().length();
      fixed += line;
      prose.merge(length, 1, Integer::sum);
      store.ifPresent(each -> {
        storeFixed.merge(each, (long) line, Long::sum);
        storeProse.computeIfAbsent(each, _ -> new TreeMap<>()).merge(length, 1, Integer::sum);
      });
    }
  }

  public IndexStats stats(int nodes, long summedLength, String hash) {
    SortedMap<String, StoreSums> perStore = new TreeMap<>();
    stores.forEach(store ->
        perStore.put(
            store,
            new StoreSums(
                storeProse.getOrDefault(store, new TreeMap<>()),
                storeFixed.getOrDefault(store, 0L))));
    return new IndexStats(nodes, summedLength, prose, fixed, stores, perStore, hash);
  }
}
