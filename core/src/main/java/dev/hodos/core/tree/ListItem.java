package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;
import java.util.List;

public record ListItem(List<Block> blocks, Span span) implements Block {

  public ListItem {
    blocks = List.copyOf(blocks);
  }
}
