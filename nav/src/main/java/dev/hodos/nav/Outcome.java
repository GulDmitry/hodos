package dev.hodos.nav;

import dev.hodos.core.nav.Ending;
import java.util.List;
import java.util.Optional;

public record Outcome(Ending ending, List<String> named, Optional<String> cause) {

  public Outcome {
    named = List.copyOf(named);
  }
}
