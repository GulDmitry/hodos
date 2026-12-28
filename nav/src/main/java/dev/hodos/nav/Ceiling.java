package dev.hodos.nav;

import dev.hodos.core.nav.Case;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class Ceiling {

  private final Function<String, List<String>> ranking;

  public Ceiling(Function<String, List<String>> ranking) {
    this.ranking = ranking;
  }

  public static String header(List<Integer> sizes) {
    return "arm\tcase\tmrr"
        + sizes.stream().map(k -> "\tfound@" + k).reduce("", String::concat)
        + "\n";
  }

  public String text(List<Case> cases, List<Integer> sizes) {
    List<Case> gold = withGold(cases);
    List<List<String>> ranked = gold.stream().map(each -> ranking.apply(each.task())).toList();
    StringBuilder text = new StringBuilder();
    for (int k : sizes) {
      int found = 0;
      double recall = 0;
      for (int at = 0; at < gold.size(); at++) {
        List<String> top = ranked.get(at).stream().limit(k).toList();
        long held = gold.get(at).gold().stream().filter(top::contains).count();
        recall += (double) held / gold.get(at).gold().size();
        found += held == gold.get(at).gold().size() ? 1 : 0;
      }
      text.append(
          String.format(
              Locale.ROOT,
              "k %d: %d of %d cases found, recall %.2f\n",
              k,
              found,
              gold.size(),
              gold.isEmpty() ? 0 : recall / gold.size()));
    }
    double reciprocal = 0;
    for (int at = 0; at < gold.size(); at++) {
      reciprocal += reciprocal(ranked.get(at), gold.get(at));
    }
    return text.append(
            String.format(Locale.ROOT, "mrr %.2f\n", gold.isEmpty() ? 0 : reciprocal / gold.size()))
        .toString();
  }

  public String rows(String arm, List<Case> cases, List<Integer> sizes) {
    StringBuilder rows = new StringBuilder();
    for (Case each : withGold(cases)) {
      List<String> ranked = ranking.apply(each.task());
      rows.append(
          String.format(Locale.ROOT, "%s\t%s\t%.2f", arm, each.id(), reciprocal(ranked, each)));
      for (int k : sizes) {
        rows.append(ranked.stream().limit(k).toList().containsAll(each.gold()) ? "\t1" : "\t0");
      }
      rows.append('\n');
    }
    return rows.toString();
  }

  private static List<Case> withGold(List<Case> cases) {
    return cases.stream().filter(each -> !each.gold().isEmpty()).toList();
  }

  private static double reciprocal(List<String> ranked, Case each) {
    for (int at = 0; at < ranked.size(); at++) {
      if (each.gold().contains(ranked.get(at))) {
        return 1.0 / (at + 1);
      }
    }
    return 0;
  }
}
