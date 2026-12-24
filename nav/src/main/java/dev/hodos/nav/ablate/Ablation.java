package dev.hodos.nav.ablate;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.ClusteredError;
import dev.hodos.nav.Paired;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record Ablation(
    Threshold threshold,
    List<ArmSpec> arms,
    List<Ran> clean,
    List<Ran> injected,
    OptionalDouble cost) {

  public Ablation {
    arms = List.copyOf(arms);
    clean = List.copyOf(clean);
    injected = List.copyOf(injected);
  }

  public String text() {
    StringBuilder text = new StringBuilder();
    arms.forEach(arm -> text.append(line(arm)));
    text.append(
        String.format(
            Locale.ROOT,
            "cost: %d input and %d output tokens, %s\n",
            tokens(ran -> ran.transcript().usage().inputTokens()),
            tokens(ran -> ran.transcript().usage().outputTokens()),
            cost.isPresent() ? String.format(Locale.ROOT, "%.2f", cost.getAsDouble()) : "unknown"));
    return text.toString();
  }

  private String line(ArmSpec arm) {
    Map<String, Double> before = perCase(clean, arm);
    Map<String, Double> after = perCase(injected, arm);
    ClusteredError error =
        ClusteredError.of(
            after.entrySet().stream()
                .filter(entry -> before.containsKey(entry.getKey()))
                .map(entry ->
                    new Paired(
                        entry.getKey().substring(0, entry.getKey().indexOf('\n')),
                        entry.getValue() - before.getOrDefault(entry.getKey(), 0.0)))
                .toList());
    return String.format(
        Locale.ROOT,
        "%s, %s injected at rate %.2f: %s %.2f clean, %.2f injected; paired change %.2f, %s;"
            + " threshold %.2f: %s\n",
        arm.label(),
        threshold.defect(),
        threshold.rate(),
        threshold.metric().name().toLowerCase(Locale.ROOT),
        mean(before),
        mean(after),
        error.mean(),
        error.text(),
        threshold.change(),
        error.error().isPresent() && error.high() < 0 && error.high() <= threshold.change()
            ? "gates"
            : "advises");
  }

  private Map<String, Double> perCase(List<Ran> runs, ArmSpec arm) {
    return runs.stream()
        .filter(ran -> ran.transcript().spec().equals(arm) && !ran.score().control())
        .collect(
            Collectors.groupingBy(
                ran -> ran.corpus() + "\n" + ran.asked().id(),
                TreeMap::new,
                Collectors.averagingDouble(ran -> read(ran.score().accuracy()))));
  }

  private double read(Accuracy accuracy) {
    return switch (threshold.metric()) {
      case RECALL -> accuracy.recall();
      case PRECISION -> accuracy.precision();
      case F1 -> accuracy.f1();
    };
  }

  private int tokens(ToIntFunction<Ran> read) {
    return Stream.concat(clean.stream(), injected.stream()).mapToInt(read).sum();
  }

  private static double mean(Map<String, Double> perCase) {
    return perCase.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
  }
}
