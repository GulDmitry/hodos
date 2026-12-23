package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.Optional;
import java.util.stream.Collectors;

public final class FlatIndex {

  private final int cap;

  public FlatIndex(int cap) {
    this.cap = cap;
  }

  public String render(Index index) {
    return index.nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .map(node -> node.id() + " " + node.summary() + "\n")
        .collect(Collectors.joining());
  }

  public Optional<String> over(String flat) {
    int tokens = Tokens.of(flat);
    return tokens > cap
        ? Optional.of("the flat index holds " + tokens + " tokens, over its cap of " + cap)
        : Optional.empty();
  }
}
