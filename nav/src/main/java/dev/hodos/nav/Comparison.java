package dev.hodos.nav;

import dev.hodos.core.nav.Score;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * The three metrics of one hodos arm against the plain baseline, paired by case: precision (f1 and
 * precision not lower), tokens (billed tokens lower, tokens read beside them) and the weaker model
 * (the arm's f1 and precision not lower than a stronger model's baseline). hodos wins when the
 * first two hold.
 */
public record Comparison(
    String arm, String baseline, int cases, int withGold, List<Row> rows, boolean few) {

  public static final int FEW = 20;

  private static final double EPSILON = 1e-9;
  private static final int ONE = 1;

  public static Comparison of(
      List<Measured> hodos, List<Measured> raw, Optional<List<Measured>> stronger) {
    String arm = one(hodos);
    String baseline = one(raw);
    Map<String, Measured> mine = byCase(hodos, arm);
    Map<String, Measured> base = byCase(raw, baseline);
    same(mine, arm, base, baseline);
    Optional<Map<String, Measured>> big = stronger.map(runs -> byCase(runs, one(runs)));
    big.ifPresent(runs -> same(mine, arm, runs, "the stronger baseline"));
    List<String> gold =
        mine.values().stream()
            .filter(each -> !each.score().control())
            .map(each -> each.score().caseId())
            .toList();
    boolean few = gold.size() < FEW;
    List<Row> rows = new ArrayList<>();
    rows.add(precision(mine, base, gold, few));
    rows.add(tokens(mine, base, few));
    rows.add(weaker(mine, big, gold, few));
    return new Comparison(arm, baseline, mine.size(), gold.size(), rows, few);
  }

  public boolean wins() {
    return rows.stream().limit(2).allMatch(row -> row.verdict() == Verdict.HOLDS);
  }

  public String text() {
    return String.format(
            Locale.ROOT,
            "comparison: %s against %s, %d cases, %d with gold%s\n",
            arm,
            baseline,
            cases,
            withGold,
            few ? ", few cases" : "")
        + rows.stream()
            .map(row -> row.name() + ": " + row.verdict().label() + row.detail() + "\n")
            .collect(Collectors.joining())
        + "wins: "
        + (wins() ? "yes" : "no")
        + "\n";
  }

  private static Row precision(
      Map<String, Measured> mine, Map<String, Measured> base, List<String> gold, boolean few) {
    if (gold.isEmpty()) {
      return new Row("precision", Verdict.UNMEASURED, "; no case has gold");
    }
    double f1 = mean(gold, mine, base, run -> run.score().accuracy().f1());
    double precision = mean(gold, mine, base, run -> run.score().accuracy().precision());
    Verdict verdict = f1 >= -EPSILON && precision >= -EPSILON ? Verdict.HOLDS : Verdict.FAILS;
    return new Row(
        "precision",
        verdict,
        String.format(
                Locale.ROOT,
                "; f1 %s, precision %s, recall %s",
                change(gold, mine, base, run -> run.score().accuracy().f1()),
                change(gold, mine, base, run -> run.score().accuracy().precision()),
                change(gold, mine, base, run -> run.score().accuracy().recall()))
            + few(few));
  }

  private static Row tokens(Map<String, Measured> mine, Map<String, Measured> base, boolean few) {
    List<String> all = List.copyOf(mine.keySet());
    double billed = mean(all, mine, base, Measured::billed);
    return new Row(
        "tokens",
        billed < -EPSILON ? Verdict.HOLDS : Verdict.FAILS,
        String.format(
                Locale.ROOT,
                "; billed %s, read %s",
                change(all, mine, base, Measured::billed),
                change(all, mine, base, run -> run.score().effort().tokensRead()))
            + few(few));
  }

  private static Row weaker(
      Map<String, Measured> mine,
      Optional<Map<String, Measured>> stronger,
      List<String> gold,
      boolean few) {
    if (stronger.isEmpty() || gold.isEmpty()) {
      return new Row("weaker model", Verdict.UNMEASURED, "");
    }
    Map<String, Measured> big = stronger.get();
    double f1 = mean(gold, mine, big, run -> run.score().accuracy().f1());
    double precision = mean(gold, mine, big, run -> run.score().accuracy().precision());
    return new Row(
        "weaker model",
        f1 >= -EPSILON && precision >= -EPSILON ? Verdict.HOLDS : Verdict.FAILS,
        String.format(
                Locale.ROOT,
                "; f1 %.2f against %.2f, precision %.2f against %.2f",
                average(gold, mine, run -> run.score().accuracy().f1()),
                average(gold, big, run -> run.score().accuracy().f1()),
                average(gold, mine, run -> run.score().accuracy().precision()),
                average(gold, big, run -> run.score().accuracy().precision()))
            + few(few));
  }

  private static String few(boolean few) {
    return few ? "; few cases" : "";
  }

  private static double average(
      List<String> ids, Map<String, Measured> runs, ToDoubleFunction<Measured> value) {
    return ids.stream().mapToDouble(id -> value.applyAsDouble(runs.get(id))).average().orElse(0);
  }

  private static double mean(
      List<String> ids,
      Map<String, Measured> mine,
      Map<String, Measured> base,
      ToDoubleFunction<Measured> value) {
    return average(ids, mine, value) - average(ids, base, value);
  }

  private static String change(
      List<String> ids,
      Map<String, Measured> mine,
      Map<String, Measured> base,
      ToDoubleFunction<Measured> value) {
    ClusteredError error =
        ClusteredError.of(
            ids.stream()
                .map(id ->
                    new Paired(
                        id, value.applyAsDouble(mine.get(id)) - value.applyAsDouble(base.get(id))))
                .toList());
    return String.format(
        Locale.ROOT,
        "%+.2f (error %s)",
        error.mean(),
        error.error().stream()
            .mapToObj(each -> String.format(Locale.ROOT, "%.2f", each))
            .findFirst()
            .orElse("unknown"));
  }

  private static String one(List<Measured> runs) {
    Set<String> arms =
        runs.stream().map(Measured::arm).collect(Collectors.toCollection(TreeSet::new));
    if (arms.size() != ONE) {
      throw new ComparisonException(
          "a runs folder holds one arm, this one holds " + (arms.isEmpty() ? "none" : arms));
    }
    return arms.iterator().next();
  }

  private static Map<String, Measured> byCase(List<Measured> runs, String arm) {
    Map<String, Measured> byCase = new TreeMap<>();
    for (Measured run : runs) {
      if (byCase.put(run.score().caseId(), run) != null) {
        throw new ComparisonException(
            "the runs of `" + arm + "` hold the case `" + run.score().caseId() + "` twice");
      }
    }
    return byCase;
  }

  private static void same(
      Map<String, Measured> mine, String arm, Map<String, Measured> other, String name) {
    Set<String> onlyMine = new TreeSet<>(mine.keySet());
    onlyMine.removeAll(other.keySet());
    Set<String> onlyOther = new TreeSet<>(other.keySet());
    onlyOther.removeAll(mine.keySet());
    if (!onlyMine.isEmpty() || !onlyOther.isEmpty()) {
      throw new ComparisonException(
          "the runs hold different cases: only in `"
              + arm
              + "`: "
              + onlyMine
              + "; only in `"
              + name
              + "`: "
              + onlyOther);
    }
  }

  public enum Verdict {
    HOLDS,
    FAILS,
    UNMEASURED;

    String label() {
      return name().toLowerCase(Locale.ROOT);
    }
  }

  public record Measured(String arm, Score score, double billed) {}

  public record Row(String name, Verdict verdict, String detail) {}
}
