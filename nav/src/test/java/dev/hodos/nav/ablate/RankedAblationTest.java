package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Metric;
import dev.hodos.core.nav.Threshold;
import dev.hodos.core.port.SpecTree;
import dev.hodos.nav.Corpus;
import java.util.List;
import org.junit.jupiter.api.Test;

class RankedAblationTest {

  @Test
  void adviceThatRaisesTheRankingByLessThanItsThresholdFails() {
    SpecTree tree = new TestTreeBuilder().tree();
    Corpus clean = new TestRankedCorpusBuilder().corpus(tree);
    Case sign = new TestRankedCaseBuilder().ask("c1", "sign in", "a#sign-in");

    String report =
        new RankedAblation(new Threshold("flatten-index", Metric.MRR, 0.1, 0.03), List.of(Arm.FLAT))
            .report(false, List.of(sign), List.of(clean), List.of(clean));

    assertThat(report)
        .isEqualTo(
            "flat, flatten-index injected at rate 0.10: mrr 1.00 clean, 1.00 injected; paired"
                + " change 0.00, clustered error unknown, 95% from 0.00 to 0.00 over 1 clusters,"
                + " few clusters; threshold 0.03: fails\n"
                + "ranked: no model called\n");
  }

  @Test
  void adviceThatRaisesTheRankingByItsThresholdHolds() {
    SpecTree tree = new TestTreeBuilder().tree();
    Corpus clean = new TestRankedCorpusBuilder().corpus(tree);
    Corpus damaged =
        new TestRankedCorpusBuilder().corpus(new TestTreeBuilder().without("a#sign-out").tree());
    Case sign = new TestRankedCaseBuilder().ask("c1", "sign in", "a#sign-in");
    Case out = new TestRankedCaseBuilder().ask("c2", "sign out", "a#sign-out");

    String report =
        new RankedAblation(new Threshold("flatten-index", Metric.MRR, 0.1, 0.01), List.of(Arm.FLAT))
            .report(true, List.of(sign, out), List.of(damaged), List.of(clean));

    assertThat(report)
        .isEqualTo(
            "a\tflatten-index\tflat\tmrr\t0.50\t1.00\t0.50\tunknown\t0.50\t0.50\t0.01\tholds\n");
  }

  @Test
  void classWhoseThresholdNamesMetricReadFromAnswerIsRefused() {
    assertThatThrownBy(
            () -> new RankedAblation(new Threshold("orphan", Metric.RECALL, 0.1, -0.05), List.of()))
        .isInstanceOf(CaseException.class)
        .hasMessageContaining("needs mrr or recall-at-10");
  }

  @Test
  void aCaseNamingNoCorpusAmongSeveralFailsNamingTheCorpora() {
    SpecTree tree = new TestTreeBuilder().tree();
    Corpus one = new TestRankedCorpusBuilder().named("one").corpus(tree);
    Corpus two = new TestRankedCorpusBuilder().named("two").corpus(tree);
    Case sign = new TestRankedCaseBuilder().ask("c1", "sign in", "a#sign-in");
    RankedAblation ablation =
        new RankedAblation(new Threshold("orphan", Metric.MRR, 0.1, -0.05), List.of(Arm.FLAT));

    assertThatThrownBy(
            () -> ablation.report(false, List.of(sign), List.of(one, two), List.of(one, two)))
        .isInstanceOf(CaseException.class)
        .hasMessage("the case `c1` names no corpus among [one, two]");
  }

  @Test
  void aKindWhoseChangeCannotBeMeasuredIsPrintedAsNotMeasuredWithItsReason() {
    Threshold threshold = new Threshold("split-node", Metric.MRR, 0.1, 0.03);

    assertThat(RankedAblation.notMeasured(threshold, "no ablation", false))
        .isEqualTo("split-node: not measured, no ablation\n");
    assertThat(RankedAblation.notMeasured(threshold, "no ablation", true))
        .isEqualTo(
            "-\tsplit-node\t-\tmrr\tunknown\tunknown\tunknown\tunknown\tunknown\tunknown\t0.03"
                + "\tnot measured: no ablation\n");
  }
}
