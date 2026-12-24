package dev.hodos.nav;

import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Score;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

public record BenchReport(List<Arm> arms, List<Ran> runs) {

  public BenchReport {
    arms = List.copyOf(arms);
    runs = List.copyOf(runs);
  }

  public String text() {
    StringBuilder text = new StringBuilder();
    for (Arm arm : arms) {
      text.append(
          String.format(
              Locale.ROOT,
              "%s: recall %.2f, precision %.2f, f1 %.2f; abstained %.2f on %d controls; %d tokens"
                  + " read\n",
              label(arm),
              mean(perCase(arm, false, score -> score.accuracy().recall())),
              mean(perCase(arm, false, score -> score.accuracy().precision())),
              mean(perCase(arm, false, score -> score.accuracy().f1())),
              mean(perCase(arm, true, score -> score.accuracy().abstained() ? 1 : 0)),
              perCase(arm, true, _ -> 0).size(),
              runs.stream()
                  .filter(ran -> ran.transcript().arm() == arm)
                  .mapToInt(ran -> ran.score().effort().tokensRead())
                  .sum()));
    }
    arms.stream().skip(1).forEach(arm -> text.append(difference(arm)));
    return text.toString();
  }

  private String difference(Arm arm) {
    Map<String, Double> baseline = perCase(arms.getFirst(), false, score -> score.accuracy().f1());
    Map<String, Double> other = perCase(arm, false, score -> score.accuracy().f1());
    ClusteredError error =
        ClusteredError.of(
            other.entrySet().stream()
                .map(entry ->
                    new Paired(
                        entry.getKey().substring(0, entry.getKey().indexOf('\n')),
                        entry.getValue() - baseline.getOrDefault(entry.getKey(), 0.0)))
                .toList());
    return String.format(
        Locale.ROOT,
        "%s - %s: f1 %.2f, clustered error %s, 95%% from %.2f to %.2f over %d clusters%s\n",
        label(arm),
        label(arms.getFirst()),
        error.mean(),
        error.error().stream()
            .mapToObj(each -> String.format(Locale.ROOT, "%.2f", each))
            .findFirst()
            .orElse("unknown"),
        error.low(),
        error.high(),
        error.clusters(),
        error.few() ? ", few clusters" : "");
  }

  private Map<String, Double> perCase(Arm arm, boolean control, ToDoubleFunction<Score> value) {
    return runs.stream()
        .filter(ran -> ran.transcript().arm() == arm && ran.score().control() == control)
        .collect(
            Collectors.groupingBy(
                ran -> ran.corpus() + "\n" + ran.asked().id(),
                TreeMap::new,
                Collectors.averagingDouble(ran -> value.applyAsDouble(ran.score()))));
  }

  private static double mean(Map<String, Double> perCase) {
    return perCase.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
  }

  private static String label(Arm arm) {
    return arm.name().toLowerCase(Locale.ROOT);
  }
}
