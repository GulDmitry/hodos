package dev.hodos.core.index;

import dev.hodos.core.page.Tokens;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

final class SummaryLevel {

  private static final int BATCH = 512;

  private final int cap;
  private final IndexShape shape;

  SummaryLevel(int cap, IndexShape shape) {
    this.cap = cap;
    this.shape = shape;
  }

  int of(IndexReads reads, String prefix) {
    Optional<IndexStats> sums =
        prefix.isEmpty() && shape == IndexShape.FULL ? reads.flatStats() : Optional.empty();
    if (sums.isPresent()) {
      return fit(sums.get().proseLengths(), Tokens.chars(cap) - sums.get().fixedChars());
    }
    return scanned(reads, prefix);
  }

  private int scanned(IndexReads reads, String prefix) {
    SortedMap<Integer, Integer> lengths = new TreeMap<>();
    long fixed = 0;
    String heading = null;
    String after = prefix;
    List<IndexNode> batch = reads.requirements(after, BATCH);
    boolean inside = true;
    while (inside && !batch.isEmpty()) {
      for (IndexNode node : batch) {
        inside = node.id().startsWith(prefix);
        if (!inside) {
          break;
        }
        fixed += shape.name(node).length() + FlatIndex.LINE_MARKS;
        String capability = shape.capability(node);
        if (shape.grouped() && !capability.equals(heading)) {
          heading = capability;
          fixed += shape.heading(capability).length();
        }
        lengths.merge(shape.prose(node).text().length(), 1, Integer::sum);
        after = node.id();
      }
      batch = inside ? reads.requirements(after, BATCH) : batch;
    }
    return fit(lengths, Tokens.chars(cap) - fixed);
  }

  private static int fit(SortedMap<Integer, Integer> lengths, long budget) {
    int low = 0;
    int high = lengths.isEmpty() ? 0 : lengths.lastKey();
    while (low < high) {
      int middle = (low + high + 1) / 2;
      long sum = 0;
      for (Map.Entry<Integer, Integer> each : lengths.entrySet()) {
        sum += (long) Math.min(each.getKey(), middle) * each.getValue();
      }
      if (sum <= budget) {
        low = middle;
      } else {
        high = middle - 1;
      }
    }
    return low;
  }
}
