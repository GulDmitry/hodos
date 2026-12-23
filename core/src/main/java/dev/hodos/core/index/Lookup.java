package dev.hodos.core.index;

import java.util.Optional;

public final class Lookup {

  private final Index index;

  public Lookup(Index index) {
    this.index = index;
  }

  public Optional<IndexNode> node(String id) {
    return index.nodes().stream().filter(node -> node.id().equals(id)).findFirst();
  }

  public String unknown(String id) {
    return "no node has the id `"
        + id
        + "`"
        + index.terms().stream()
            .filter(term -> term.aliases().contains(id))
            .findFirst()
            .map(term ->
                "; it is an alias of the term `"
                    + term.name()
                    + "` (`"
                    + term.node()
                    + "`), not an id")
            .orElse("");
  }
}
