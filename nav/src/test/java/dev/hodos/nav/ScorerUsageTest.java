package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Step;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.Turn;
import dev.hodos.core.port.Usage;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScorerUsageTest {

  private final Transcript cached =
      new Transcript(
          "abc-1",
          Arm.FLAT,
          Optional.empty(),
          0,
          List.of(),
          0,
          new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
          new Usage(100, 0, 2000, 5000));

  @Test
  void callOfListedToolThatCannotAnswerIsCountedAsWrongToolCall() {
    Case asked =
        new TestCaseBuilder().gold(CaseClass.SINGLE, "check#requirement:links-resolve").build();
    FakeModel model =
        new FakeModel(
            List.of(
                new Turn(
                    "",
                    List.of(
                        new ToolCall("c1", "open", Map.of("id", "check#nothing")),
                        new ToolCall("c2", "search", Map.of("query", "links")),
                        new ToolCall(
                            "c3", "open", Map.of("id", "check#requirement:links-resolve"))),
                    0,
                    0),
                new Turn(
                    "",
                    List.of(
                        new ToolCall(
                            "c4", "answer", Map.of("ids", "check#requirement:links-resolve"))),
                    0,
                    0)));

    Score score = new Scorer().score(asked, new TestRunBuilder().run(model, asked).getFirst());

    assertThat(score.effort().wrongToolCalls()).isEqualTo(1);
  }

  @ParameterizedTest
  @CsvSource({"grep, false", "open, true", "spec_open, true"})
  void runCallsVerbWhenOneOfItsToolsIsVerbUnderAnyName(String tool, boolean called) {
    Score score =
        new Scorer()
            .score(
                new TestCaseBuilder().gold(CaseClass.SINGLE, "check#a").build(),
                new Transcript(
                    "abc-1",
                    Arm.MIXED,
                    Optional.empty(),
                    0,
                    List.of(
                        new Step(
                            new ToolCall("c1", tool, Map.of("id", "check#a")),
                            20,
                            List.of(),
                            false,
                            false)),
                    1,
                    new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
                    new Usage(0, 0)));

    assertThat(score.effort().calledVerb()).isEqualTo(called);
  }

  @ParameterizedTest
  @CsvSource({"1.25, 0.1, 3100.0", "1, 1, 7100.0"})
  void cacheWriteAndReadWeightsBillTheCachedTokens(double write, double read, double billed) {
    assertThat(
            new Scorer()
                .billed(
                    cached,
                    new Spending(
                        OptionalDouble.of(1),
                        OptionalDouble.of(1),
                        OptionalDouble.empty(),
                        OptionalDouble.empty(),
                        OptionalDouble.of(write),
                        OptionalDouble.of(read))))
        .isEqualTo(billed);
  }

  @Test
  void withoutCachePriceKeysBilledEqualsEveryInputToken() {
    assertThat(
            new Scorer()
                .billed(
                    cached,
                    new Spending(
                        OptionalDouble.of(1),
                        OptionalDouble.of(1),
                        OptionalDouble.empty(),
                        OptionalDouble.empty())))
        .isEqualTo(7100.0);
  }
}
