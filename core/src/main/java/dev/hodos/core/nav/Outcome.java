package dev.hodos.core.nav;

import java.util.List;
import java.util.Optional;

public record Outcome(Ending ending, List<String> named, Optional<String> cause) {

  public Outcome {
    named = List.copyOf(named);
  }
}
