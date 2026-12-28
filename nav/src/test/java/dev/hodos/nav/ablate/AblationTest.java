package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Metric;
import dev.hodos.core.nav.Threshold;
import dev.hodos.nav.ClusteredError;
import dev.hodos.nav.TestRanBuilder;
import java.util.List;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AblationTest {

  @Test
  void duplicateTitlesInjectedIntoTenthOfRequirementsReportPairedChangeOfPrecisionAndThreshold() {
    Ablation ablation =
        new Ablation(
            new Threshold("duplicate-title", Metric.PRECISION, 0.1, -0.05),
            List.of(ArmSpec.of(Arm.FLAT)),
            List.of(
                new TestRanBuilder()
                    .corpus("one")
                    .gold("abc-1", new Accuracy(1, 1, 1, false))
                    .build(),
                new TestRanBuilder()
                    .corpus("two")
                    .gold("abc-2", new Accuracy(1, 1, 1, false))
                    .build()),
            List.of(
                new TestRanBuilder()
                    .corpus("one")
                    .gold("abc-1", new Accuracy(1, 0.5, 0.67, false))
                    .build(),
                new TestRanBuilder()
                    .corpus("two")
                    .gold("abc-2", new Accuracy(1, 0.5, 0.67, false))
                    .build()),
            OptionalDouble.empty());

    assertThat(ablation.text())
        .startsWith(
            "flat, duplicate-title injected at rate 0.10: precision 1.00 clean, 0.50 injected;"
                + " paired change -0.50, clustered error 0.00, 95% from -0.50 to -0.50 over 2"
                + " clusters, few clusters; threshold -0.05: gates\n");
  }

  @Test
  void noChangeAtZeroThresholdAdvises() {
    Ablation ablation =
        new Ablation(
            new Threshold("orphan", Metric.RECALL, 0.1, 0),
            List.of(ArmSpec.of(Arm.FLAT)),
            List.of(
                new TestRanBuilder()
                    .corpus("x")
                    .gold("abc-3", new Accuracy(0.8, 1, 0.9, false))
                    .build(),
                new TestRanBuilder()
                    .corpus("y")
                    .gold("abc-4", new Accuracy(0.6, 1, 0.75, false))
                    .build()),
            List.of(
                new TestRanBuilder()
                    .corpus("x")
                    .gold("abc-3", new Accuracy(0.8, 1, 0.9, false))
                    .build(),
                new TestRanBuilder()
                    .corpus("y")
                    .gold("abc-4", new Accuracy(0.6, 1, 0.75, false))
                    .build()),
            OptionalDouble.empty());

    assertThat(ablation.text()).contains("threshold 0.00: advises\n");
  }

  @Test
  void reportHoldsTheCostBesideThePairedChange() {
    Ablation ablation =
        new Ablation(
            new Threshold("orphan", Metric.RECALL, 0.1, -0.05),
            List.of(ArmSpec.of(Arm.FLAT)),
            List.of(
                new TestRanBuilder()
                    .gold("abc-1", new Accuracy(1, 1, 1, false))
                    .usage(100, 20)
                    .build()),
            List.of(
                new TestRanBuilder()
                    .gold("abc-1", new Accuracy(1, 1, 1, false))
                    .usage(50, 10)
                    .build()),
            OptionalDouble.of(0.42));

    assertThat(ablation.text())
        .isEqualTo(
            "flat, orphan injected at rate 0.10: recall 1.00 clean, 1.00 injected; paired change"
                + " 0.00, clustered error unknown, 95% from 0.00 to 0.00 over 1 clusters, few"
                + " clusters; threshold -0.05: advises\n"
                + "cost: 150 input and 30 output tokens, 0.42\n");
  }

  @Test
  void unknownPriceLeavesTheCostUnknown() {
    Ablation ablation =
        new Ablation(
            new Threshold("orphan", Metric.F1, 0.1, -0.05),
            List.of(),
            List.of(),
            List.of(),
            OptionalDouble.empty());

    assertThat(ablation.text()).isEqualTo("cost: 0 input and 0 output tokens, unknown\n");
  }

  @ParameterizedTest
  @CsvSource({
    "0.50, 0.50, 0.50, holds",
    "0.50, 0.49, 0.50, fails",
    "-0.05, -0.15, -0.05, gates",
    "-0.05, -0.15, -0.04, advises",
    "0.00, -0.20, -0.10, gates"
  })
  void verdictReadsTheDirectionOfTheThresholdAndItsBoundary(
      double change, double low, double high, String verdict) {
    ClusteredError error = new ClusteredError(low, OptionalDouble.of(0.01), low, high, 5);

    assertThat(Ablation.verdict(new Threshold("x", Metric.MRR, 0.1, change), error))
        .isEqualTo(verdict);
  }
}
