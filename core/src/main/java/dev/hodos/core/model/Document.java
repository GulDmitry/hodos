package dev.hodos.core.model;

import java.util.List;
import java.util.Set;

public record Document(String path, Set<String> anchors, List<Link> links) {

  public Document {
    anchors = Set.copyOf(anchors);
    links = List.copyOf(links);
  }
}
