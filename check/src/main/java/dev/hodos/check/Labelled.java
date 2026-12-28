package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import java.util.List;
import java.util.Map;

public record Labelled(int right, int labelled, int unlabelled) {

  public static Labelled of(List<Finding> findings, Map<String, Boolean> labels) {
    List<Boolean> held =
        findings.stream()
            .map(finding -> labels.get(finding.path() + ":" + finding.line()))
            .toList();
    int right = (int) held.stream().filter(Boolean.TRUE::equals).count();
    int labelled = (int) held.stream().filter(label -> label != null).count();
    return new Labelled(right, labelled, held.size() - labelled);
  }

  public String printed() {
    return "precision: " + right + " of " + labelled + ", " + unlabelled + " unlabelled";
  }
}
