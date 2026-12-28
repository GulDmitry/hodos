package dev.hodos.nav;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Score;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

public record BenchReport(List<ArmSpec> arms, List<Ran> runs, Spending spending, Calls calls) {

  public BenchReport(List<ArmSpec> arms, List<Ran> runs) {
    this(
        arms,
        runs,
        new Spending(
            OptionalDouble.empty(),
            OptionalDouble.empty(),
            OptionalDouble.empty(),
            OptionalDouble.empty()),
        new Calls(0, 0));
  }

  public BenchReport {
    arms = List.copyOf(arms);
    runs = List.copyOf(runs);
  }

  public String text() {
    StringBuilder text = new StringBuilder();
    for (ArmSpec arm : arms) {
      text.append(
          String.format(
              Locale.ROOT,
              "%s: recall %.2f, precision %.2f, f1 %.2f; abstained %.2f on %d controls; %d tokens"
                  + " read, %.0f billed\n",
              arm.label(),
              mean(perCase(arm, false, score -> score.accuracy().recall())),
              mean(perCase(arm, false, score -> score.accuracy().precision())),
              mean(perCase(arm, false, score -> score.accuracy().f1())),
              mean(perCase(arm, true, score -> score.accuracy().abstained() ? 1 : 0)),
              perCase(arm, true, _ -> 0).size(),
              runs.stream()
                  .filter(ran -> ran.transcript().spec().equals(arm))
                  .mapToInt(ran -> ran.score().effort().tokensRead())
                  .sum(),
              runs.stream()
                  .filter(ran -> ran.transcript().spec().equals(arm))
                  .mapToDouble(ran ->
                      spending.billed(
                          ran.transcript().usage().inputTokens(),
                          ran.transcript().usage().cacheWritten(),
                          ran.transcript().usage().cacheRead()))
                  .sum()));
    }
    arms.stream().skip(1).forEach(arm -> text.append(difference(arm)));
    text.append(calls.text());
    return text.toString();
  }

  private String difference(ArmSpec arm) {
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
        "%s - %s: f1 %.2f, %s\n",
        arm.label(),
        arms.getFirst().label(),
        error.mean(),
        error.text());
  }

  private Map<String, Double> perCase(ArmSpec arm, boolean control, ToDoubleFunction<Score> value) {
    return runs.stream()
        .filter(ran -> ran.transcript().spec().equals(arm) && ran.score().control() == control)
        .collect(
            Collectors.groupingBy(
                ran -> ran.corpus() + "\n" + ran.asked().id(),
                TreeMap::new,
                Collectors.averagingDouble(ran -> value.applyAsDouble(ran.score()))));
  }

  private static double mean(Map<String, Double> perCase) {
    return perCase.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
  }
}
