package dev.hodos.core.index;

import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * What a ranking and a cut need from the whole index: the node count and summed length for the
 * average, the summary lengths in characters for the flat index, and the index's hash.
 */
public record IndexStats(
    int nodes, long summedLength, SortedMap<Integer, Integer> summaryLengths, String hash) {

  public IndexStats {
    summaryLengths = Collections.unmodifiableSortedMap(new TreeMap<>(summaryLengths));
  }
}
