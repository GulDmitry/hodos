package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.Graph;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AdviceTest {

  private final FakeSpecTree tree =
      new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Map.of());

  @Test
  void kindWithoutRecordedMeasurementIsPrintedUnmeasuredNamingItsExperimentBelowEveryMeasuredOne() {
    Advice advice =
        new Advice(
            List.of(
                (_, _) ->
                    List.of(
                        new Recommendation(
                            "split-node",
                            List.of("a.md"),
                            "divide `a.md`",
                            List.of("a.md:1: page", "a.md:9: node"),
                            new Evidence(false, "the split-node ablation of `hodos nav`"))),
                (_, _) ->
                    List.of(
                        new Recommendation(
                            "flatten-index",
                            List.of("index.md"),
                            "link every page",
                            List.of("depth 3"),
                            new Evidence(true, "docs/measurements.md#flatten-index")))));

    String text = Advice.text(advice.recommend(tree, List.of()));

    assertThat(text)
        .isEqualTo(
            """
            measured:
            - flatten-index: `index.md`
              change: link every page
              clears: depth 3
              evidence: docs/measurements.md#flatten-index
            unmeasured:
            - split-node: `a.md`
              change: divide `a.md`
              clears: a.md:1: page; a.md:9: node
              evidence: unmeasured, settled by the split-node ablation of `hodos nav`
            """);
  }

  @Test
  void measuredRecommendationsComeFirstThenByFindingsClearedMostFirstThenByKindAndTargets() {
    Evidence unmeasured = new Evidence(false, "an ablation");
    Advice advice =
        new Advice(
            List.of((_, _) ->
                List.of(
                    new Recommendation("b", List.of("x.md"), "c", List.of("1"), unmeasured),
                    new Recommendation("a", List.of("y.md"), "c", List.of("1"), unmeasured),
                    new Recommendation("a", List.of("x.md"), "c", List.of("1"), unmeasured),
                    new Recommendation("z", List.of("x.md"), "c", List.of("1", "2"), unmeasured),
                    new Recommendation(
                        "m", List.of("x.md"), "c", List.of("1"), new Evidence(true, "a run")))));

    List<Recommendation> advised = advice.recommend(tree, List.of());

    assertThat(advised)
        .extracting(recommendation -> recommendation.kind() + recommendation.targets())
        .containsExactly("m[x.md]", "z[x.md]", "a[x.md]", "a[y.md]", "b[x.md]");
  }

  @Test
  void noRecommendationPrintsNothing() {
    Advice advice = new Advice(List.of((_, _) -> List.of()));

    assertThat(Advice.text(advice.recommend(tree, List.of()))).isEmpty();
  }
}
