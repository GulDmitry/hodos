package dev.hodos.core.profile;

import java.util.List;
import java.util.Optional;

public record IgnoreRule(
    Optional<String> glob,
    Optional<String> block,
    Optional<String> heading,
    Optional<String> table,
    Optional<String> in,
    List<Integer> levels,
    Optional<String> except) {

  public IgnoreRule {
    levels = List.copyOf(levels);
  }
}
