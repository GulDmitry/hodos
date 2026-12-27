package dev.hodos.core.index;

import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

/** The sums of one store of an organization tree that its own flat index is cut by. */
public record StoreSums(SortedMap<Integer, Integer> proseLengths, long fixedChars) {

  public StoreSums {
    proseLengths = Collections.unmodifiableSortedMap(new TreeMap<>(proseLengths));
  }
}
