package dev.hodos.check;

import dev.hodos.core.config.Exemption;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.tree.Glob;
import java.util.List;

public final class Exemptions {

  private final List<Exemption> rules;

  public Exemptions(List<Exemption> exemptions) {
    rules = List.copyOf(exemptions);
  }

  public List<Finding> keep(List<Finding> findings) {
    return findings.stream().filter(finding -> !exempt(finding)).toList();
  }

  public boolean exempt(Finding finding) {
    return exempt(finding.gate(), finding.path());
  }

  public boolean exempt(String gate, String path) {
    return rules.stream()
        .filter(exemption -> exemption.gates().isEmpty() || exemption.gates().contains(gate))
        .anyMatch(exemption -> new Glob(exemption.path()).matches(path));
  }
}
