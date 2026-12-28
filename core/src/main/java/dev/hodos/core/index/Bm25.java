package dev.hodos.core.index;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.IntStream;

final class Bm25 {

  private static final double K1 = 1.2;
  private static final double B = 0.75;
  private static final double ROUNDING = 1 + 1e-9;
  private static final Comparator<Map.Entry<String, Double>> BEST =
      Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
          .thenComparing(Map.Entry.comparingByKey());

  private Bm25() {}

  static SortedMap<String, Double> scores(IndexReads reads, Collection<String> query) {
    return accumulated(reads, query, Integer.MAX_VALUE);
  }

  /**
   * The best {@code most} nodes, equal to the head of the exhaustive ranking; a block that cannot
   * reach the last score of the page is never read.
   */
  static List<Map.Entry<String, Double>> top(IndexReads reads, Collection<String> query, int most) {
    return accumulated(reads, query, most).entrySet().stream().sorted(BEST).limit(most).toList();
  }

  /** The first {@code needed} nodes of the ranking that {@code keep} accepts. */
  static List<IndexNode> best(
      IndexReads reads, Collection<String> query, Predicate<IndexNode> keep, long needed) {
    IndexReads once = new OneSearchReads(reads);
    long asked = Math.max(1, Math.min(needed, Integer.MAX_VALUE));
    while (true) {
      List<Map.Entry<String, Double>> got = top(once, query, (int) asked);
      List<IndexNode> kept =
          got.stream()
              .map(each -> once.node(each.getKey()))
              .flatMap(Optional::stream)
              .filter(keep)
              .toList();
      if (kept.size() >= needed || got.size() < asked || asked >= Integer.MAX_VALUE) {
        return kept;
      }
      asked = Math.min(asked * 2, Integer.MAX_VALUE);
    }
  }

  private static SortedMap<String, Double> accumulated(
      IndexReads reads, Collection<String> query, int most) {
    IndexStats stats = reads.stats();
    double average = stats.nodes() == 0 ? 1 : (double) stats.summedLength() / stats.nodes();
    List<Held> held =
        query.stream()
            .distinct()
            .sorted()
            .map(word -> held(reads.postings(word), stats.nodes(), average))
            .toList();
    double total = held.stream().mapToDouble(Held::highest).sum();
    SortedMap<String, Double> scores = new TreeMap<>();
    for (Held each : held) {
      List<Integer> blocks =
          IntStream.range(0, each.bounds().size())
              .boxed()
              .sorted(
                  Comparator.comparingDouble((Integer block) -> each.bounds().get(block))
                      .reversed())
              .toList();
      for (int block : blocks) {
        if (scores.size() >= most
            && each.bounds().get(block) + total - each.highest() < kth(scores, most)) {
          break;
        }
        each.list()
            .block(block)
            .forEach(posting -> {
              double norm = K1 * (1 - B + B * posting.length() / Math.max(average, 1));
              double count = posting.weight();
              scores.merge(
                  posting.node(), each.idf() * count * (K1 + 1) / (count + norm), Double::sum);
            });
      }
    }
    return scores;
  }

  private static Held held(PostingList list, int nodes, double average) {
    double idf = Math.log(1 + (nodes - list.count() + 0.5) / (list.count() + 0.5));
    List<Double> bounds = new ArrayList<>();
    IntStream.range(0, list.blockCount())
        .forEach(block -> {
          double count = list.blockMaxWeight(block);
          double norm = K1 * (1 - B + B * list.blockMinLength(block) / Math.max(average, 1));
          bounds.add(idf * count * (K1 + 1) / (count + norm) * ROUNDING);
        });
    return new Held(
        list, idf, bounds, bounds.stream().mapToDouble(Double::doubleValue).max().orElse(0));
  }

  private static double kth(SortedMap<String, Double> scores, int most) {
    Queue<Double> lowest = new PriorityQueue<>();
    scores
        .values()
        .forEach(score -> {
          lowest.add(score);
          if (lowest.size() > most) {
            lowest.poll();
          }
        });
    return lowest.element();
  }

  private record Held(PostingList list, double idf, List<Double> bounds, double highest) {}
}
