package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TypedFieldRecommenderTest {

  @Test
  void fieldMixingIdsAndProseIsAdvisedItsIdListUnderTheUnmeasuredHeading() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("specs/a.md", "R3", NodeKind.REQUIREMENT, 2, 3)
            .node("specs/a.md", "R4", NodeKind.REQUIREMENT, 4, 5)
            .fielded(
                "d.md", "D1", NodeKind.DECISION, Map.of("Applied in", "mostly R3, and parts of R4"))
            .fielded("d.md", "D2", NodeKind.DECISION, Map.of("Applied in", "R3 and R4"));
    Advice advice = new Advice(List.of(new TypedFieldRecommender()), _ -> Optional.empty());

    String text =
        Advice.text(advice.recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()));

    assertThat(text)
        .startsWith(
            """
            unmeasured:
            - typed-field: `d.md#D1`
              change: write the `Applied in` field of `d.md#D1` as the id list `R3, R4` and its prose apart
            """)
        .doesNotContain("D2");
  }

  @Test
  void proseFieldCitingOneIdAmongManyWordsIsNotAdvisedAnIdList() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("specs/a.md", "R3", NodeKind.REQUIREMENT, 2, 3)
            .fielded(
                "d.md",
                "D1",
                NodeKind.DECISION,
                Map.of(
                    "Why", "the owner chose this after R3, as the old page confused each reader"));

    assertThat(
            new TypedFieldRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }

  @Test
  void fieldCitingOneIdAmongThreeWordsIsAdvisedAnIdList() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("specs/a.md", "R3", NodeKind.REQUIREMENT, 2, 3)
            .fielded("d.md", "D1", NodeKind.DECISION, Map.of("Applied in", "R3 is gone"));

    assertThat(
            new TypedFieldRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::targets)
        .containsExactly(List.of("d.md#D1"));
  }

  @Test
  void wordNamingOneSectionWithoutOneNumberedIdIsProseNotOneCitedId() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("specs/a.md", "R3", NodeKind.REQUIREMENT, 2, 3)
            .node("specs/a.md", "purpose", NodeKind.SECTION, 4, 5)
            .fielded("d.md", "D1", NodeKind.DECISION, Map.of("Applied in", "R3 purpose"));

    assertThat(
            new TypedFieldRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::targets)
        .containsExactly(List.of("d.md#D1"));
  }
}
