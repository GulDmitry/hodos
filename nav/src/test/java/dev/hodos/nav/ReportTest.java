package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Totals;
import dev.hodos.core.nav.Walking;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class ReportTest {

  @Test
  void reportHoldsOneRowPerCaseAndTheTotalsOfGoldCasesAndControlsApart() {
    Report report =
        new Report(
            List.of(
                new Score(
                    "abc-1",
                    false,
                    Ending.ANSWERED,
                    new Accuracy(1, 0.5, 2.0 / 3, false),
                    new Effort(120, OptionalInt.of(60), 3, 0.5, 0, false)),
                new Score(
                    "abc-2",
                    false,
                    Ending.HOP_LIMIT,
                    new Accuracy(0, 0, 0, true),
                    new Effort(300, OptionalInt.empty(), 12, 0, 0, false)),
                new Score(
                    "abc-3",
                    true,
                    Ending.ANSWERED,
                    new Accuracy(0, 0, 0, true),
                    new Effort(80, OptionalInt.empty(), 1, 0, 0, false))));

    assertThat(report.text())
        .isEqualTo(
            """
            case recall precision f1 tokens first-gold hops gold-share wrong-tool ending
            abc-1 1.00 0.50 0.67 120 60 3 0.50 0 answered
            abc-2 0.00 0.00 0.00 300 - 12 0.00 0 hop limit
            abc-3 0.00 0.00 0.00 80 - 1 0.00 0 answered
            totals: 2 with gold, recall 0.50, precision 0.25, f1 0.33; 1 controls, abstained 1.00; \
            500 tokens read, 16 hops, 0 wrong-tool calls; a verb called in 0.00 of runs
            """);
  }

  @Test
  void reportOfNoCaseHoldsZeroTotals() {
    Report report = new Report(List.of());

    assertThat(report.totals()).isEqualTo(new Totals(0, 0, 0, 0, 0, 0, new Walking(0, 0, 0, 0)));
  }

  @Test
  void theShareOfRunsCallingVerbIsReported() {
    Report report =
        new Report(
            List.of(
                new Score(
                    "abc-1",
                    false,
                    Ending.ANSWERED,
                    new Accuracy(1, 1, 1, false),
                    new Effort(100, OptionalInt.of(50), 2, 1, 1, true)),
                new Score(
                    "abc-2",
                    false,
                    Ending.ANSWERED,
                    new Accuracy(1, 1, 1, false),
                    new Effort(100, OptionalInt.of(50), 2, 1, 2, false))));

    assertThat(report.totals().walking()).isEqualTo(new Walking(200, 4, 3, 0.5));
  }
}
