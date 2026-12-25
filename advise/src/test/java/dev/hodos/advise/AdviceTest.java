package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Measured;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.Graph;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
                            new Evidence(true, "docs/measurements.md#flatten-index")))),
            _ -> Optional.empty());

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
                        "m", List.of("x.md"), "c", List.of("1"), new Evidence(true, "a run")))),
            _ -> Optional.empty());

    List<Recommendation> advised = advice.recommend(tree, List.of());

    assertThat(advised)
        .extracting(recommendation -> recommendation.kind() + recommendation.targets())
        .containsExactly("m[x.md]", "z[x.md]", "a[x.md]", "a[y.md]", "b[x.md]");
  }

  @Test
  void kindRecordedWithItsWholeErrorIntervalBelowZeroIsPrintedHarmfulAfterTheUnmeasuredOnes() {
    Map<String, Measured> recorded =
        Map.of(
            "split-node",
            new Measured("split-node", -0.05, 0.03, "docs/measurements/advise/split-node.yml"));
    Advice advice =
        new Advice(
            List.of(
                (_, _) ->
                    List.of(
                        new Recommendation(
                            "split-node",
                            List.of("a.md"),
                            "divide `a.md`",
                            List.of(),
                            new Evidence(false, "the split-node ablation"))),
                (_, _) ->
                    List.of(
                        new Recommendation(
                            "typed-field",
                            List.of("d.md#D1"),
                            "list the ids",
                            List.of(),
                            new Evidence(false, "the typed-field ablation")))),
            kind -> Optional.ofNullable(recorded.get(kind)));

    String text = Advice.text(advice.recommend(tree, List.of()));

    assertThat(text)
        .isEqualTo(
            """
            unmeasured:
            - typed-field: `d.md#D1`
              change: list the ids
              clears:\s
              evidence: unmeasured, settled by the typed-field ablation
            harmful:
            - split-node: `a.md`
              change: divide `a.md`
              clears:\s
              evidence: harmful, `docs/measurements/advise/split-node.yml`: paired change -0.050, standard error 0.030
            """);
  }

  @Test
  void noRecommendationPrintsNothing() {
    Advice advice = new Advice(List.of((_, _) -> List.of()), _ -> Optional.empty());

    assertThat(Advice.text(advice.recommend(tree, List.of()))).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({
    "0.12, 0.03, 'paired change 0.120, standard error 0.030'",
    "0.031, 0.03, 'paired change 0.031, standard error 0.030'"
  })
  void kindRecordedWithChangeAboveItsErrorIsPrintedMeasuredNamingTheRecord(
      double change, double error, String evidence) {
    Advice advice =
        new Advice(
            List.of((_, _) ->
                List.of(
                    new Recommendation(
                        "split-node",
                        List.of("a.md"),
                        "divide `a.md`",
                        List.of("a.md:1: page"),
                        new Evidence(false, "the split-node ablation")))),
            kind ->
                Optional.of(
                    new Measured(
                        kind, change, error, "docs/measurements/advise/" + kind + ".yml")));

    String text = Advice.text(advice.recommend(tree, List.of()));

    assertThat(text)
        .isEqualTo(
            """
            measured:
            - split-node: `a.md`
              change: divide `a.md`
              clears: a.md:1: page
              evidence: `docs/measurements/advise/split-node.yml`: %s
            """
                .formatted(evidence));
  }

  @ParameterizedTest
  @CsvSource({
    "0.03, 0.03, 'paired change 0.030, standard error 0.030'",
    "-0.02, 0.03, 'paired change -0.020, standard error 0.030'",
    "-0.03, 0.03, 'paired change -0.030, standard error 0.030'"
  })
  void kindRecordedWithChangeWithinItsErrorIsPrintedMeasuredWithNoEffect(
      double change, double error, String figures) {
    Advice advice =
        new Advice(
            List.of((_, _) ->
                List.of(
                    new Recommendation(
                        "typed-field",
                        List.of("d.md#D1"),
                        "list the ids",
                        List.of(),
                        new Evidence(false, "the typed-field ablation")))),
            kind ->
                Optional.of(
                    new Measured(kind, change, error, "docs/measurements/advise/typed-field.yml")));

    List<Recommendation> advised = advice.recommend(tree, List.of());

    assertThat(advised)
        .extracting(Recommendation::evidence)
        .containsExactly(
            new Evidence(
                true, "no effect, `docs/measurements/advise/typed-field.yml`: " + figures));
  }
}
