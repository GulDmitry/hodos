package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Totals;
import dev.hodos.core.nav.Usage;
import dev.hodos.core.nav.Walking;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class NavReportJsonTest {

  @Test
  void jsonReportHoldsOneEntryPerCaseAndTheTotals() {
    String json =
        new NavReportJson()
            .write(
                List.of(
                    new Score(
                        "abc-1",
                        false,
                        Ending.HOP_LIMIT,
                        new Accuracy(0, 0, 0, true),
                        new Effort(300, OptionalInt.empty(), 12, 0, 0, false)),
                    new Score(
                        "abc-2",
                        false,
                        Ending.ANSWERED,
                        new Accuracy(1, 1, 1, false),
                        new Effort(120, OptionalInt.of(60), 2, 1, 0, false))),
                new Totals(2, 0.5, 0.5, 0.5, 0, 0, new Walking(420, 14, 0, 0)));

    assertThat(json)
        .isEqualTo(
            """
            {
              "cases" : [ {
                "id" : "abc-1",
                "control" : false,
                "ending" : "hop limit",
                "accuracy" : {
                  "recall" : 0.0,
                  "precision" : 0.0,
                  "f1" : 0.0,
                  "abstained" : true
                },
                "effort" : {
                  "tokensRead" : 300,
                  "tokensToFirstGold" : null,
                  "hops" : 12,
                  "goldShare" : 0.0,
                  "wrongToolCalls" : 0,
                  "calledVerb" : false
                }
              }, {
                "id" : "abc-2",
                "control" : false,
                "ending" : "answered",
                "accuracy" : {
                  "recall" : 1.0,
                  "precision" : 1.0,
                  "f1" : 1.0,
                  "abstained" : false
                },
                "effort" : {
                  "tokensRead" : 120,
                  "tokensToFirstGold" : 60,
                  "hops" : 2,
                  "goldShare" : 1.0,
                  "wrongToolCalls" : 0,
                  "calledVerb" : false
                }
              } ],
              "totals" : {
                "goldCases" : 2,
                "recall" : 0.5,
                "precision" : 0.5,
                "f1" : 0.5,
                "controls" : 0,
                "abstention" : 0.0,
                "walking" : {
                  "tokensRead" : 420,
                  "hops" : 14,
                  "wrongToolCalls" : 0,
                  "verbShare" : 0.0
                }
              }
            }
            """);
  }

  @Test
  void whenTheRunReadTokensFromTheCacheThenTheReportNamesThemApart() {
    String json =
        new NavReportJson()
            .write(
                List.of(),
                new Totals(0, 0, 0, 0, 0, 0, new Walking(0, 0, 0, 0)),
                new Usage(70, 30, 500, 900));

    assertThat(json)
        .contains("\"usage\" : {")
        .contains("\"inputTokens\" : 70")
        .contains("\"cacheWritten\" : 500")
        .contains("\"cacheRead\" : 900");
  }
}
