package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import java.util.List;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class BenchReportTest {

  @Test
  void reportCountsEachArmsAbstentionsOnControlsAndTheTokensItRead() {
    BenchReport report =
        new BenchReport(
            List.of(ArmSpec.of(Arm.FLAT), ArmSpec.of(Arm.ORACLE)),
            List.of(
                new TestRanBuilder()
                    .gold("abc-1", new Accuracy(1, 0.5, 0.5, false))
                    .tokensRead(100)
                    .build(),
                new TestRanBuilder()
                    .control("abc-2", new Accuracy(0, 0, 0, true))
                    .tokensRead(20)
                    .build(),
                new TestRanBuilder()
                    .arm(Arm.ORACLE)
                    .gold("abc-1", new Accuracy(1, 1, 1, false))
                    .tokensRead(30)
                    .build(),
                new TestRanBuilder()
                    .arm(Arm.ORACLE)
                    .control("abc-2", new Accuracy(0, 0, 0, false))
                    .tokensRead(5)
                    .build()));

    assertThat(report.text())
        .isEqualTo(
            """
            flat: recall 1.00, precision 0.50, f1 0.50; abstained 1.00 on 1 controls; 120 tokens read, 0 billed
            oracle: recall 1.00, precision 1.00, f1 1.00; abstained 0.00 on 1 controls; 35 tokens read, 0 billed
            oracle - flat: f1 0.50, clustered error unknown, 95% from 0.50 to 0.50 over 1 clusters, \
            few clusters
            """);
  }

  @Test
  void reportWhenEveryAnswerOfTheRunWasKeptReadsCallsZeroMade() {
    BenchReport report =
        new BenchReport(
            List.of(ArmSpec.of(Arm.FLAT)),
            List.of(
                new TestRanBuilder()
                    .gold("abc-1", new Accuracy(1, 0.5, 0.5, false))
                    .tokensRead(100)
                    .build()),
            new Spending(
                OptionalDouble.empty(),
                OptionalDouble.empty(),
                OptionalDouble.empty(),
                OptionalDouble.empty()),
            new Calls(0, 4));

    assertThat(report.text()).endsWith("calls: 0 made, 4 kept\n");
  }
}
