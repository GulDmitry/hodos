package dev.hodos.core.profile;

import java.util.List;
import java.util.Optional;

public record Selection(String kind, List<Integer> levels, Optional<String> underHeading) {

  public Selection {
    levels = List.copyOf(levels);
  }
}
