package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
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
        .map(node -> node.title() + (node.summary().isEmpty() ? "" : " " + node.summary()) + "\n")
        .collect(Collectors.joining());
  }

  public Answer of(String capability) {
    boolean known =
        index.nodes().stream()
            .anyMatch(
                node -> node.kind() == NodeKind.CAPABILITY && node.title().equals(capability));
    if (!known) {
      return Answer.refused("no capability is named `" + capability + "`");
    }
    String prefix = capability + "#";
    List<IndexNode> own =
        index.nodes().stream().filter(node -> node.id().startsWith(prefix)).toList();
    return Answer.of(
        flat.render(
            new Index(own, List.of(), List.of(), index.postings(), List.of(), index.meta())));
  }
}
