package dev.hodos.check;

import dev.hodos.core.config.Exemption;
import dev.hodos.core.model.Finding;
import java.nio.file.FileSystems;
import java.nio.file.Path;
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
        .anyMatch(exemption -> matches(exemption.path(), finding.path()));
  }

  private static boolean matches(String glob, String path) {
    return FileSystems.getDefault().getPathMatcher("glob:" + glob).matches(Path.of(path));
  }
}
