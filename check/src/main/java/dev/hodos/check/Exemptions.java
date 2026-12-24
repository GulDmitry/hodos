package dev.hodos.check;

import dev.hodos.core.config.Exemption;
import dev.hodos.core.model.Finding;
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

  private boolean exempt(Finding finding) {
    return rules.stream()
        .filter(
            exemption -> exemption.gates().isEmpty() || exemption.gates().contains(finding.gate()))
        .anyMatch(exemption -> new Glob(exemption.path()).matches(finding.path()));
  }
}
