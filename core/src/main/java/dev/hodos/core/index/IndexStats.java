package dev.hodos.core.index;

import java.util.Collections;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * What a ranking and a cut need from the whole index: the node count and summed length for the
 * average, for the flat index the characters its lines fix, the lengths of their summaries and the
 * stores they come from, and the index's hash.
 */
public record IndexStats(
    int nodes,
    long summedLength,
    SortedMap<Integer, Integer> proseLengths,
    long fixedChars,
    SortedSet<String> stores,
    String hash) {

  public IndexStats {
    proseLengths = Collections.unmodifiableSortedMap(new TreeMap<>(proseLengths));
    stores = Collections.unmodifiableSortedSet(new TreeSet<>(stores));
  }
}
