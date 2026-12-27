package dev.hodos.core.index;

import java.util.List;

/**
 * Requirements read a batch at a time, so a reader going line by line reads one batch, not one
 * line.
 */
final class RequirementWindow {

  private static final int BATCH = 32;

  private final IndexReads reads;
  private List<IndexNode> held = List.of();
  private boolean whole;

  RequirementWindow(IndexReads reads) {
    this.reads = reads;
  }

  /** Up to {@code most} requirements whose id is after {@code id}, in id order. */
  List<IndexNode> after(String id, int most) {
    int at = firstAfter(id);
    if (at + most > held.size() && !whole) {
      held = reads.requirements(id, BATCH);
      whole = held.size() < BATCH;
      at = 0;
    }
    return held.subList(Math.min(at, held.size()), Math.min(at + most, held.size()));
  }

  private int firstAfter(String id) {
    int low = 0;
    int high = held.size();
    while (low < high) {
      int middle = (low + high) >>> 1;
      if (held.get(middle).id().compareTo(id) > 0) {
        high = middle;
      } else {
        low = middle + 1;
      }
    }
    return low;
  }
}
