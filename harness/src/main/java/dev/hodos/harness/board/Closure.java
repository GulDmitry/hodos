package dev.hodos.harness.board;

import java.util.List;
import java.util.Optional;

// The Done tasks whose files went, or why one stays.
public record Closure(List<String> ids, Optional<String> failure) {

  public Closure {
    ids = List.copyOf(ids);
  }
}
