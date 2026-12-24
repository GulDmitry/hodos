package dev.hodos.core.tree;

import java.util.List;

/** A file an agent loads that is no page of the tree: its path from the root, text and comments. */
public record EntryFile(String path, String text, List<Comment> comments) {

  public EntryFile {
    comments = List.copyOf(comments);
  }
}
