package dev.hodos.core.profile;

import java.util.List;
import java.util.Optional;

public record IdRule(
    List<Column> column, Optional<String> pattern, Optional<String> headingPattern) {

  public IdRule {
    column = List.copyOf(column);
  }
}
