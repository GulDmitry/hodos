package dev.hodos.core.config;

import dev.hodos.core.nav.Arm;
import java.util.List;
import java.util.Optional;

public record Navigation(
    NavLimits limits,
    Optional<ModelSettings> model,
    Optional<ModelSettings> embedding,
    boolean privateCorpus,
    List<Arm> arms,
    int seeds,
    Spending spending,
    Advisory advisory) {

  public static final int SEEDS = 3;

  public Navigation {
    arms = List.copyOf(arms);
  }
}
