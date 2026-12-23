package dev.hodos.core.config;

import java.util.List;
import java.util.Optional;

public record Configuration(
    String profile,
    List<String> roots,
    List<Exemption> exempt,
    Budgets budgets,
    String leakTerms,
    Optional<String> index,
    Caps caps) {

  public Configuration {
    roots = List.copyOf(roots);
    exempt = List.copyOf(exempt);
  }
}
