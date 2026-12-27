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
    GateSettings settings) {

  public Configuration {
    exempt = List.copyOf(exempt);
  }

  public Navigation nav() {
    return settings.nav();
  }

  public Wording wording() {
    return settings.wording();
  }

  public Commands commands() {
    return settings.commands();
  }

  public Gating gating() {
    return settings.gating();
  }

  public AppIndexSettings appIndex() {
    return settings.appIndex();
  }

  public OrgSettings org() {
    return settings.org();
  }
}
