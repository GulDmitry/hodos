package dev.hodos.core.config;

import java.util.List;
import java.util.Optional;

public record Reach(List<String> roots, Optional<String> siteRoot) {

  public Reach {
    roots = List.copyOf(roots);
  }
}
