package dev.hodos.nav;

import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Totals;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

public record Report(List<Score> rows) {

  public Report {
    rows = List.copyOf(rows);
  }

  public Totals totals() {
    long gold = rows.stream().filter(row -> !row.control()).count();
    return new Totals(
        gold,
        mean(false, row -> row.accuracy().recall()),
        mean(false, row -> row.accuracy().precision()),
        mean(false, row -> row.accuracy().f1()),
        rows.size() - gold,
        mean(true, row -> row.accuracy().abstained() ? 1 : 0),
        rows.stream().mapToInt(row -> row.effort().tokensRead()).sum(),
        rows.stream().mapToInt(row -> row.effort().hops()).sum());
  }

  public String text() {
    Totals totals = totals();
    return "case recall precision f1 tokens first-gold hops gold-share ending\n"
        + rows.stream().map(Report::row).collect(Collectors.joining())
        + String.format(
            Locale.ROOT,
            "totals: %d with gold, recall %.2f, precision %.2f, f1 %.2f; %d controls, abstained"
                + " %.2f; %d tokens read, %d hops\n",
            totals.goldCases(),
            totals.recall(),
            totals.precision(),
            totals.f1(),
            totals.controls(),
            totals.abstention(),
            totals.tokensRead(),
            totals.hops());
  }

  private static String row(Score row) {
    return String.format(
        Locale.ROOT,
        "%s %.2f %.2f %.2f %d %s %d %.2f %s\n",
        row.caseId(),
        row.accuracy().recall(),
        row.accuracy().precision(),
        row.accuracy().f1(),
        row.effort().tokensRead(),
        row.effort().tokensToFirstGold().stream().mapToObj(String::valueOf).findFirst().orElse("-"),
        row.effort().hops(),
        row.effort().goldShare(),
        row.ending().label());
  }

  private double mean(boolean control, ToDoubleFunction<Score> value) {
    return rows.stream()
        .filter(row -> row.control() == control)
        .mapToDouble(value)
        .average()
        .orElse(0);
  }
}
