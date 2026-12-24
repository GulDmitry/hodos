package dev.hodos.core.config;

import java.util.List;
import java.util.Optional;

public record Configuration(
    String profile,
    Reach reach,
    List<Exemption> exempt,
    Budgets budgets,
    String leakTerms,
    Optional<String> index,
    Caps caps,
    SourceCode code) {

  public Configuration {
    exempt = List.copyOf(exempt);
  }
}
