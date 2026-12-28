package dev.hodos.core.index;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

public final class Hybrid {

  private static final int RANK_CONSTANT = 60;

  private Hybrid() {}

  public static List<String> fused(List<String> lexical, List<String> dense) {
    Map<String, Double> scores = new TreeMap<>();
    IntStream.range(0, lexical.size())
        .forEach(at -> scores.merge(lexical.get(at), share(at), Double::sum));
    IntStream.range(0, dense.size())
        .forEach(at -> scores.merge(dense.get(at), share(at), Double::sum));
    return scores.entrySet().stream()
        .sorted(
            Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()))
        .map(Map.Entry::getKey)
        .toList();
  }

  private static double share(int at) {
    return 1.0 / (RANK_CONSTANT + at + 1);
  }
}
