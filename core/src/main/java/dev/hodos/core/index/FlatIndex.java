package dev.hodos.core.index;

import dev.hodos.core.page.Lines;
import java.util.List;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.TreeSet;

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
    int level = new SummaryLevel(cap, shape).of(reads, prefix);
    RequirementWindow window = new RequirementWindow(reads);
    return key -> line(reads, window, prefix, level, key);
  }

  /**
   * The flat index of a tree: one list, or for two stores or more one list a store, each headed by
   * its store and under its own cap, read by range.
   */
  public Lines flat(IndexReads reads) {
    NavigableSet<String> held =
        new TreeSet<>(reads.flatStats().map(IndexStats::stores).orElseGet(() -> scanned(reads)));
    return held.size() >= MIN_STORES ? new StoreLines(this, reads, held) : requirements(reads, "");
  }

  public String renderAll(IndexReads reads) {
    StringBuilder rendered = new StringBuilder();
    flat(reads).forEach(rendered::append);
    return rendered.toString();
  }

  private NavigableSet<String> scanned(IndexReads reads) {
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
        (heads ? shape.heading(capability) : "")
            + rendered(shape.name(node), new Summary(level).cut(shape.prose(node)).orElse(""));
    boolean last = next.size() < 2 || !next.get(1).id().startsWith(prefix);
    return Optional.of(new Lines.Line(node.id(), text, last));
  }

  private static String rendered(String id, String summary) {
    return summary.isEmpty() ? id + "\n" : id + " " + summary + "\n";
  }
}
