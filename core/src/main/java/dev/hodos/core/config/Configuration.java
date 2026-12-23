package dev.hodos.core.config;

import java.util.List;

public record Configuration(
    String profile, List<String> roots, List<Exemption> exempt, Budgets budgets, String leakTerms) {

  public Configuration {
    roots = List.copyOf(roots);
    exempt = List.copyOf(exempt);
  }
}
