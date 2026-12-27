package dev.hodos.core.index;

import dev.hodos.core.page.Lines;
import dev.hodos.core.page.Tokens;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public final class FlatIndex {

  static final int LINE_MARKS = 2;
  private static final int MIN_STORES = 2;
  private static final int BATCH = 512;

  private final int cap;
  private final IndexShape shape;

  public FlatIndex(int cap) {
    this(cap, IndexShape.FULL);
  }

  public FlatIndex(int cap, IndexShape shape) {
    this.cap = cap;
    this.shape = shape;
  }

  public int cap() {
    return cap;
  }

  public String render(IndexReads reads) {
    StringBuilder rendered = new StringBuilder();
    requirements(reads, "").forEach(rendered::append);
    return rendered.toString();
  }

  /**
   * The lines of the requirements whose id starts with the prefix, read from the index by range. A
   * summary is cut so that the lines fit the cap, and when the ids alone pass it every line is its
   * id alone: the index is never refused.
   */
  public Lines requirements(IndexReads reads, String prefix) {
    int level = level(reads, prefix);
    RequirementWindow window = new RequirementWindow(reads);
    return key -> line(reads, window, prefix, level, key);
  }

  /** One flat index a store, each under its own cap; empty for a tree of fewer than two stores. */
  public SortedMap<String, String> stores(IndexReads reads) {
    SortedSet<String> held =
        reads.flatStats().map(IndexStats::stores).orElseGet(() -> scanned(reads));
    SortedMap<String, String> flats = new TreeMap<>();
    if (held.size() >= MIN_STORES) {
      held.forEach(store -> flats.put(store, render(new StoreReads(reads, store))));
    }
    return flats;
  }

  /** The flat index of a tree: one list, or one list a store, each headed by its store. */
  public Lines flat(IndexReads reads) {
    SortedMap<String, String> flats = stores(reads);
    return flats.isEmpty()
        ? requirements(reads, "")
        : Lines.of(
            flats.entrySet().stream()
                .map(flat -> "# " + flat.getKey() + "\n" + flat.getValue())
                .collect(Collectors.joining()));
  }

  public String renderAll(IndexReads reads) {
    StringBuilder rendered = new StringBuilder();
    flat(reads).forEach(rendered::append);
    return rendered.toString();
  }

  private SortedSet<String> scanned(IndexReads reads) {
    NavigableSet<String> held = new TreeSet<>();
    String after = "";
    List<IndexNode> batch = reads.requirements(after, BATCH);
    while (!batch.isEmpty()) {
      batch.forEach(node -> StoreFolders.of(node.span().file()).ifPresent(held::add));
      after = batch.getLast().id();
      batch = reads.requirements(after, BATCH);
    }
    return held;
  }

  private int level(IndexReads reads, String prefix) {
    Optional<IndexStats> sums =
        prefix.isEmpty() && shape == IndexShape.FULL ? reads.flatStats() : Optional.empty();
    if (sums.isPresent()) {
      return fit(sums.get().proseLengths(), Tokens.chars(cap) - sums.get().fixedChars());
    }
    SortedMap<Integer, Integer> lengths = new TreeMap<>();
    int fixed = 0;
    String heading = null;
    String after = prefix;
    List<IndexNode> batch = reads.requirements(after, BATCH);
    while (!batch.isEmpty() && batch.getFirst().id().startsWith(prefix)) {
      for (IndexNode node : batch) {
        if (!node.id().startsWith(prefix)) {
          return fit(lengths, Tokens.chars(cap) - fixed);
        }
        fixed += shape.name(node).length() + LINE_MARKS;
        String capability = shape.capability(node);
        if (shape.grouped() && !capability.equals(heading)) {
          heading = capability;
          fixed += heading(capability).length();
        }
        lengths.merge(shape.prose(node).text().length(), 1, Integer::sum);
        after = node.id();
      }
      batch = reads.requirements(after, BATCH);
    }
    return fit(lengths, Tokens.chars(cap) - fixed);
  }

  private Optional<Lines.Line> line(
      IndexReads reads, RequirementWindow window, String prefix, int level, String key) {
    List<IndexNode> next = window.after(key.compareTo(prefix) < 0 ? prefix : key, 2);
    if (next.isEmpty() || !next.getFirst().id().startsWith(prefix)) {
      return Optional.empty();
    }
    IndexNode node = next.getFirst();
    String capability = shape.capability(node);
    boolean heads =
        shape.grouped()
            && (key.isEmpty()
                || reads.node(key).map(shape::capability).filter(capability::equals).isEmpty());
    String text =
        (heads ? heading(capability) : "")
            + rendered(shape.name(node), new Summary(level).cut(shape.prose(node)).orElse(""));
    boolean last = next.size() < 2 || !next.get(1).id().startsWith(prefix);
    return Optional.of(new Lines.Line(node.id(), text, last));
  }

  private static String heading(String capability) {
    return "## " + capability + "#requirement:\n";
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

  private static String rendered(String id, String summary) {
    return summary.isEmpty() ? id + "\n" : id + " " + summary + "\n";
  }
}
