package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class Bm25Test {

  @Test
  void wordHeldByTwoOfThreeNodesScoresEachByLuceneDefaultsOnceHoweverOftenAsked() {
    Postings postings =
        new Postings(
            new TreeMap<>(Map.of("gate", new TreeMap<>(Map.of("a", 3, "b", 1)))),
            new TreeMap<>(Map.of("a", 6, "b", 2, "c", 4)));

    Map<String, Double> scores = Bm25.scores(postings, List.of("gate", "gate", "anchor"));

    assertThat(scores).containsOnlyKeys("a", "b");
    assertThat(scores.get("a")).isCloseTo(0.667_101_925_381_044_1, within(1e-12));
    assertThat(scores.get("b")).isCloseTo(0.590_861_705_337_496_3, within(1e-12));
  }
}
