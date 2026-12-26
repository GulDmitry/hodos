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

  public String text(List<Case> cases, List<Integer> sizes) {
    List<Case> gold = cases.stream().filter(each -> !each.gold().isEmpty()).toList();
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
    return text.toString();
  }
}
