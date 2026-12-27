package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.finding.FrozenFinding;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public final class Baseline {

  private static final String ID = "baseline";

  private final List<FrozenFinding> stored;

  public Baseline(List<FrozenFinding> stored) {
    this.stored = List.copyOf(stored);
  }

  public List<Finding> judge(List<Finding> found, Set<String> gates) {
    Map<FrozenFinding, Integer> left = new HashMap<>();
    stored.stream()
        .filter(entry -> gates.contains(entry.gate()))
        .forEach(entry -> left.merge(entry, 1, Integer::sum));
    List<Finding> fresh = new ArrayList<>();
    for (Finding finding : found) {
      if (left.getOrDefault(finding.frozen(), 0) > 0) {
        left.merge(finding.frozen(), -1, Integer::sum);
      } else {
        fresh.add(finding);
      }
    }
    Stream<Finding> stale =
        left.entrySet().stream()
            .flatMap(entry -> Stream.generate(entry::getKey).limit(entry.getValue()))
            .map(entry ->
                new Finding(
                    ID,
                    entry.path(),
                    1,
                    "entry of gate `" + entry.gate() + "` matches no finding: " + entry.message()));
    return Stream.concat(fresh.stream(), stale)
        .sorted(
            Comparator.comparing(Finding::path)
                .thenComparingInt(Finding::line)
                .thenComparing(Finding::gate)
                .thenComparing(Finding::message))
        .toList();
  }
}
