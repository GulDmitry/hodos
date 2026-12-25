package dev.hodos.core.config;

import java.util.List;

public record Configuration(
    String profile,
    Reach reach,
    List<Exemption> exempt,
    Budgets budgets,
    Disclosure disclosure,
    Caps caps,
    Layers layers,
    Navigation nav,
    Wording wording,
    Commands commands,
    Drift drift,
    AppIndexSettings appIndex) {

  public Configuration {
    exempt = List.copyOf(exempt);
  }
}
