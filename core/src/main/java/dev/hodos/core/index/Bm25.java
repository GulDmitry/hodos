package dev.hodos.core.index;

import java.util.Collection;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

final class Bm25 {

  private static final double K1 = 1.2;
  private static final double B = 0.75;

  private Bm25() {}

  static SortedMap<String, Double> scores(Postings postings, Collection<String> query) {
    SortedMap<String, Double> scores = new TreeMap<>();
    int nodes = postings.lengths().size();
    double average =
        postings.lengths().values().stream().mapToInt(Integer::intValue).average().orElse(1);
    query.stream()
        .distinct()
        .sorted()
        .map(word -> postings.words().getOrDefault(word, new TreeMap<>()))
        .forEach(holding -> {
          double idf = Math.log(1 + (nodes - holding.size() + 0.5) / (holding.size() + 0.5));
          for (Map.Entry<String, Integer> posting : holding.entrySet()) {
            double count = posting.getValue();
            double length = postings.lengths().getOrDefault(posting.getKey(), 0);
            double norm = K1 * (1 - B + B * length / Math.max(average, 1));
            scores.merge(posting.getKey(), idf * count * (K1 + 1) / (count + norm), Double::sum);
          }
        });
    return scores;
  }
}
