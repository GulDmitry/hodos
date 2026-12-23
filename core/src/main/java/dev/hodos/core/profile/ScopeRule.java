package dev.hodos.core.profile;

import java.util.List;
import java.util.Optional;

public record ScopeRule(
    String name,
    Optional<String> parent,
    Optional<String> from,
    boolean exports,
    Optional<Source> alias,
    List<String> under) {

  public ScopeRule {
    under = List.copyOf(under);
  }
}
