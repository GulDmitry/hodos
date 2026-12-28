package dev.hodos.core.index;

import dev.hodos.core.port.SpecTree;
import java.util.function.Supplier;

public record Reading(SpecTree tree, Supplier<Dense> ranking) {

  public Dense dense() {
    return ranking.get();
  }
}
