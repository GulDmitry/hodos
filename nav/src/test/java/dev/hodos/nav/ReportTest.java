package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Totals;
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
                    new Effort(120, OptionalInt.of(60), 3, 0.5)),
                new Score(
                    "abc-2",
                    false,
                    Ending.HOP_LIMIT,
                    new Accuracy(0, 0, 0, true),
                    new Effort(300, OptionalInt.empty(), 12, 0)),
                new Score(
                    "abc-3",
                    true,
                    Ending.ANSWERED,
                    new Accuracy(0, 0, 0, true),
                    new Effort(80, OptionalInt.empty(), 1, 0))));

    assertThat(report.text())
        .isEqualTo(
            """
            case recall precision f1 tokens first-gold hops gold-share ending
            abc-1 1.00 0.50 0.67 120 60 3 0.50 answered
            abc-2 0.00 0.00 0.00 300 - 12 0.00 hop limit
            abc-3 0.00 0.00 0.00 80 - 1 0.00 answered
            totals: 2 with gold, recall 0.50, precision 0.25, f1 0.33; 1 controls, abstained 1.00; \
            500 tokens read, 16 hops
            """);
  }

  @Test
  void reportOfNoCaseHoldsZeroTotals() {
    Report report = new Report(List.of());

    assertThat(report.totals()).isEqualTo(new Totals(0, 0, 0, 0, 0, 0, 0, 0));
  }
}
