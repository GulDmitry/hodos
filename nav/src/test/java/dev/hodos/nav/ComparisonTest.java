package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.nav.Comparison.Measured;
import dev.hodos.nav.Comparison.Verdict;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ComparisonTest {

  @Test
  void armWithEqualF1AndLowerBilledTokensHoldsPrecisionAndTokens() {
    Comparison comparison =
        Comparison.of(
            List.of(
                TestMeasuredBuilder.run(Arm.FLAT, "a", 0.5, 0.5, 800),
                TestMeasuredBuilder.run(Arm.FLAT, "b", 1, 1, 900)),
            List.of(
                TestMeasuredBuilder.run(Arm.RAW, "a", 0.5, 0.5, 2000),
                TestMeasuredBuilder.run(Arm.RAW, "b", 1, 1, 2400)),
            Optional.empty());

    assertThat(comparison.rows().get(0).verdict()).isEqualTo(Verdict.HOLDS);
    assertThat(comparison.rows().get(1).verdict()).isEqualTo(Verdict.HOLDS);
    assertThat(comparison.wins()).isTrue();
    assertThat(comparison.text())
        .contains("comparison: flat against raw, 2 cases, 2 with gold, few cases\n")
        .contains("precision: holds; f1 +0.00 (error 0.00)")
        .contains("tokens: holds; billed -1350.00 (error 150.00)");
  }

  @Test
  void noStrongerRunLeavesTheWeakerModelRowUnmeasured() {
    Comparison comparison =
        Comparison.of(
            List.of(TestMeasuredBuilder.run(Arm.FLAT, "a", 1, 1, 800)),
            List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 1, 1, 2000)),
            Optional.empty());

    assertThat(comparison.rows().get(2).verdict()).isEqualTo(Verdict.UNMEASURED);
    assertThat(comparison.text()).contains("weaker model: unmeasured\n");
  }

  @Test
  void strongerRunGivenReadsHoldsOrFailsWithBothF1Values() {
    Comparison holds =
        Comparison.of(
            List.of(TestMeasuredBuilder.run(Arm.FLAT, "a", 0.8, 0.8, 800)),
            List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 0.6, 0.6, 2000)),
            Optional.of(List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 0.7, 0.7, 5000))));
    Comparison fails =
        Comparison.of(
            List.of(TestMeasuredBuilder.run(Arm.FLAT, "a", 0.5, 0.8, 800)),
            List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 0.6, 0.6, 2000)),
            Optional.of(List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 0.7, 0.7, 5000))));

    assertThat(holds.text()).contains("weaker model: holds; f1 0.80 against 0.70");
    assertThat(fails.text()).contains("weaker model: fails; f1 0.50 against 0.70");
  }

  @Test
  void armWithLowerPrecisionFailsTheFirstMetricAndDoesNotWin() {
    Comparison comparison =
        Comparison.of(
            List.of(TestMeasuredBuilder.run(Arm.FLAT, "a", 0.9, 0.4, 800)),
            List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 0.5, 0.6, 2000)),
            Optional.empty());

    assertThat(comparison.rows().get(0).verdict()).isEqualTo(Verdict.FAILS);
    assertThat(comparison.wins()).isFalse();
  }

  @Test
  void armWithMoreBilledTokensFailsTheSecondMetric() {
    Comparison comparison =
        Comparison.of(
            List.of(TestMeasuredBuilder.run(Arm.FLAT, "a", 1, 1, 3000)),
            List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 1, 1, 2000)),
            Optional.empty());

    assertThat(comparison.rows().get(1).verdict()).isEqualTo(Verdict.FAILS);
  }

  @Test
  void baselineAndArmHoldingDifferentCasesNameTheCasesAndStop() {
    assertThatThrownBy(() ->
            Comparison.of(
                List.of(
                    TestMeasuredBuilder.run(Arm.FLAT, "a", 1, 1, 1),
                    TestMeasuredBuilder.run(Arm.FLAT, "c", 1, 1, 1)),
                List.of(
                    TestMeasuredBuilder.run(Arm.RAW, "a", 1, 1, 1),
                    TestMeasuredBuilder.run(Arm.RAW, "b", 1, 1, 1)),
                Optional.empty()))
        .isInstanceOf(ComparisonException.class)
        .hasMessageContaining("only in `flat`: [c]")
        .hasMessageContaining("only in `raw`: [b]");
  }

  @Test
  void runsFolderHoldingTwoArmsStops() {
    assertThatThrownBy(() ->
            Comparison.of(
                List.of(
                    TestMeasuredBuilder.run(Arm.FLAT, "a", 1, 1, 1),
                    TestMeasuredBuilder.run(Arm.SEARCH, "b", 1, 1, 1)),
                List.of(TestMeasuredBuilder.run(Arm.RAW, "a", 1, 1, 1)),
                Optional.empty()))
        .isInstanceOf(ComparisonException.class)
        .hasMessageContaining("[flat, search]");
  }

  @Test
  void twentyCasesAreNotFew() {
    List<Measured> mine =
        IntStream.range(0, 20)
            .mapToObj(each -> TestMeasuredBuilder.run(Arm.FLAT, "c" + each, 1, 1, 1))
            .toList();
    List<Measured> base =
        IntStream.range(0, 20)
            .mapToObj(each -> TestMeasuredBuilder.run(Arm.RAW, "c" + each, 1, 1, 2))
            .toList();

    assertThat(Comparison.of(mine, base, Optional.empty()).text()).doesNotContain("few cases");
  }

  @Test
  void twentyCasesOfWhichTwoAreControlsAreFewForEighteenHoldGold() {
    List<Measured> mine =
        IntStream.range(0, 20)
            .mapToObj(each ->
                each < 2
                    ? new Measured(
                        "flat",
                        new TestRanBuilder()
                            .arm(Arm.FLAT)
                            .control("c" + each, new Accuracy(0, 0, 0, false))
                            .build()
                            .score(),
                        1)
                    : TestMeasuredBuilder.run(Arm.FLAT, "c" + each, 1, 1, 1))
            .toList();
    List<Measured> base =
        IntStream.range(0, 20)
            .mapToObj(each -> TestMeasuredBuilder.run(Arm.RAW, "c" + each, 1, 1, 2))
            .toList();

    assertThat(Comparison.of(mine, base, Optional.empty()).text())
        .contains("20 cases, 18 with gold, few cases\n");
  }
}
