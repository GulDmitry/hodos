package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.page.Answer;
import java.util.stream.Collectors;

public final class CapabilityLines {

  private final Index index;
  private final FlatIndex flat;

  public CapabilityLines(Index index, FlatIndex flat) {
    this.index = index;
    this.flat = flat;
  }

  public String all() {
    return index.nodes().stream()
        .filter(node -> node.kind() == NodeKind.CAPABILITY)
        .map(node -> {
          String purpose = purpose(node);
          return name(node) + (purpose.isEmpty() ? "" : " " + purpose) + "\n";
        })
        .collect(Collectors.joining());
  }

  public Answer of(String capability) {
    boolean known =
        index.nodes().stream()
            .anyMatch(node -> node.kind() == NodeKind.CAPABILITY && name(node).equals(capability));
    if (!known) {
      return Answer.refused("no capability is named `" + capability + "`");
    }
    String prefix = capability + "#";
    return Answer.of(flat.render(index.where(node -> node.id().startsWith(prefix))));
  }

  private static String name(IndexNode node) {
    return node.id().substring(0, node.id().indexOf('#'));
  }

  private static String purpose(IndexNode node) {
    return node.summary().isEmpty() ? node.fields().getOrDefault("purpose", "") : node.summary();
  }
}
