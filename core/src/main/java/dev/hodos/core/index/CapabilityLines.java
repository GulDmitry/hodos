package dev.hodos.core.index;

import dev.hodos.core.page.Answer;
import dev.hodos.core.page.Lines;
import java.util.List;
import java.util.Optional;

public final class CapabilityLines {

  private static final int BATCH = 256;

  private final IndexReads reads;
  private final FlatIndex flat;

  public CapabilityLines(IndexReads reads, FlatIndex flat) {
    this.reads = reads;
    this.flat = flat;
  }

  public String all() {
    StringBuilder lines = new StringBuilder();
    String after = "";
    List<IndexNode> batch = reads.capabilities(after, BATCH);
    while (!batch.isEmpty()) {
      for (IndexNode node : batch) {
        String purpose = purpose(node);
        lines.append(name(node)).append(purpose.isEmpty() ? "" : " " + purpose).append("\n");
        after = node.id();
      }
      batch = reads.capabilities(after, BATCH);
    }
    return lines.toString();
  }

  public Answer of(String capability) {
    return lines(capability)
        .map(lines -> {
          StringBuilder text = new StringBuilder();
          lines.forEach(text::append);
          return Answer.of(text.toString());
        })
        .orElseGet(() -> unknown(capability));
  }

  /** The lines of one capability's requirements, or none when no capability has the name. */
  public Optional<Lines> lines(String capability) {
    String prefix = capability + "#";
    boolean known =
        reads.capabilities(prefix, 1).stream().anyMatch(node -> node.id().startsWith(prefix));
    return known ? Optional.of(flat.requirements(reads, prefix)) : Optional.empty();
  }

  private static Answer unknown(String capability) {
    return Answer.refused("no capability is named `" + capability + "`");
  }

  private static String name(IndexNode node) {
    return node.id().substring(0, node.id().indexOf('#'));
  }

  private static String purpose(IndexNode node) {
    return node.summary().isEmpty() ? node.fields().getOrDefault("purpose", "") : node.summary();
  }
}
