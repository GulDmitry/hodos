package dev.hodos.core.config;

import java.util.List;

public record Configuration(
    String profile,
    Reach reach,
    List<Exemption> exempt,
    Budgets budgets,
    String leakTerms,
    Caps caps,
    SourceCode code,
    NavLimits nav) {

  public Configuration {
    exempt = List.copyOf(exempt);
  }
}
