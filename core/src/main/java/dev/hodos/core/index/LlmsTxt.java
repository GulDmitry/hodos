package dev.hodos.core.index;

import java.util.List;
import java.util.function.Consumer;

public final class LlmsTxt {

  private static final int BATCH = 256;

  private LlmsTxt() {}

  public static String render(IndexReads reads) {
    StringBuilder text = new StringBuilder();
    write(reads, text::append);
    return text.toString();
  }

  /** Writes the export in pieces, the requirements read by range, never held together. */
  public static void write(IndexReads reads, Consumer<String> sink) {
    int count = 0;
    String after = "";
    List<IndexNode> batch = reads.requirements(after, BATCH);
    while (!batch.isEmpty()) {
      count += batch.size();
      after = batch.getLast().id();
      batch = reads.requirements(after, BATCH);
    }
    sink.accept(
        "# Specifications\n\n> "
            + count
            + " requirements, each its title, its source with its anchor and its summary.\n\n"
            + "## Requirements\n\n");
    after = "";
    batch = reads.requirements(after, BATCH);
    while (!batch.isEmpty()) {
      batch.forEach(node -> sink.accept(line(node)));
      after = batch.getLast().id();
      batch = reads.requirements(after, BATCH);
    }
  }

  private static String line(IndexNode node) {
    return "- ["
        + node.title()
        + "]("
        + node.span().file()
        + (node.anchor().isEmpty() ? "" : "#" + node.anchor())
        + "): "
        + node.summary()
        + "\n";
  }
}
