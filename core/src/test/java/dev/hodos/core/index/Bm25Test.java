package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class Bm25Test {

  @Test
  void wordHeldByTwoOfThreeNodesScoresEachByLuceneDefaultsOnceHoweverOftenAsked() {
    Postings postings =
        new Postings(
            new TreeMap<>(Map.of("gate", new TreeMap<>(Map.of("a", 3, "b", 1)))),
            new TreeMap<>(Map.of("a", 6, "b", 2, "c", 4)));

    Index index =
        new Index(
            List.of(),
            List.of(),
            List.of(),
            postings,
            List.of(),
            IndexMeta.of("", "", "", new TreeMap<>()));

    Map<String, Double> scores = Bm25.scores(index, List.of("gate", "gate", "anchor"));

    assertThat(scores).containsOnlyKeys("a", "b");
    assertThat(scores.get("a")).isCloseTo(0.667_101_925_381_044_1, within(1e-12));
    assertThat(scores.get("b")).isCloseTo(0.590_861_705_337_496_3, within(1e-12));
  }

  @Test
  void whenTheBestNodesStandInTheFirstBlockThenTopEqualsExhaustiveRankingAndNoOtherBlockIsRead() {
    SortedMap<String, Integer> holding = new TreeMap<>();
    SortedMap<String, Integer> lengths = new TreeMap<>();
    IntStream.range(0, 300)
        .forEach(at -> {
          String id = String.format("n%03d", at);
          holding.put(id, at < 2 ? 9 : 1);
          lengths.put(id, 10);
        });
    Index index =
        new Index(
            List.of(),
            List.of(),
            List.of(),
            new Postings(new TreeMap<>(Map.of("gate", holding)), lengths),
            List.of(),
            IndexMeta.of("", "", "", new TreeMap<>()));
    FakeCountingIndexReads counting = new FakeCountingIndexReads(index);

    List<Map.Entry<String, Double>> top = Bm25.top(counting, List.of("gate"), 2);

    assertThat(PostingList.BLOCK).isEqualTo(128);
    assertThat(index.postings("gate").blockCount()).isEqualTo(3);
    assertThat(top)
        .isEqualTo(
            Bm25.scores(index, List.of("gate")).entrySet().stream()
                .sorted(
                    Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(2)
                .toList());
    assertThat(top).extracting(Map.Entry::getKey).containsExactly("n000", "n001");
    assertThat(counting.blocksRead()).containsExactly(0);
  }

  @Test
  void
      whenAKindFilteredSearchNeedsThreeDoublingRoundsThenEachBlockIsReadOnceAndTheTopEqualsTheRanking() {
    SortedMap<String, Integer> holding = new TreeMap<>();
    SortedMap<String, Integer> lengths = new TreeMap<>();
    List<IndexNode> nodes = new ArrayList<>();
    IntStream.range(0, 300)
        .forEach(at -> {
          String id = String.format("n%03d", at);
          holding.put(id, at < 4 ? 9 - at : 1);
          lengths.put(id, 10);
          nodes.add(
              new IndexNode(
                  id,
                  at == 3 ? NodeKind.REQUIREMENT : NodeKind.SCENARIO,
                  new Span("specs/a/spec.md", 1, 1),
                  "",
                  1,
                  "",
                  new TreeMap<>()));
        });
    Index index =
        new Index(
            nodes,
            List.of(),
            List.of(),
            new Postings(new TreeMap<>(Map.of("gate", holding)), lengths),
            List.of(),
            IndexMeta.of("", "", "", new TreeMap<>()));
    FakeCountingIndexReads counting = new FakeCountingIndexReads(index);

    List<IndexNode> best =
        Bm25.best(counting, List.of("gate"), node -> node.kind() == NodeKind.REQUIREMENT, 1);

    assertThat(best).extracting(IndexNode::id).containsExactly("n003");
    assertThat(counting.blocksRead()).containsExactly(0);
    assertThat(counting.headerEntriesRead()).isEqualTo(6);
  }
}
