package dev.hodos.core.tree;

import java.util.List;
import java.util.Optional;

/**
 * One file as blocks in source order, naming no format; every node holds the lines it was read
 * from. The header is present only when the file opens with a comment.
 */
public record DocumentTree(String file, Optional<Header> header, List<Block> blocks) {

  public DocumentTree {
    blocks = List.copyOf(blocks);
  }
}
