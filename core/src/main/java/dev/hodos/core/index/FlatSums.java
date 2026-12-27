package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.NavigableSet;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The sums of an index the flat index is cut by, gathered node by node while the index is built.
 */
public final class FlatSums {

  private final SortedMap<Integer, Integer> prose = new TreeMap<>();
  private final NavigableSet<String> stores = new TreeSet<>();
  private long fixed;

  public void add(IndexNode node) {
    StoreFolders.of(node.span().file()).ifPresent(stores::add);
    if (node.kind() == NodeKind.REQUIREMENT) {
      fixed += IndexShape.FULL.name(node).length() + FlatIndex.LINE_MARKS;
      prose.merge(IndexShape.FULL.prose(node).text().length(), 1, Integer::sum);
    }
  }

  public IndexStats stats(int nodes, long summedLength, String hash) {
    return new IndexStats(nodes, summedLength, prose, fixed, stores, hash);
  }
}
