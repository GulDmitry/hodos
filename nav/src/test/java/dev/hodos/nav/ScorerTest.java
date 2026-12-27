package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Origin;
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
import java.util.OptionalInt;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScorerTest {

  @Test
  void oneOfTwoGoldAndOneOtherNamedScoresRecallHalfAndPrecisionHalf() {
    Score score =
        new Scorer()
            .score(
                new TestCaseBuilder()
                    .task("Which rules hold for links and anchors?")
                    .gold(CaseClass.SEVERAL, "check#a", "check#b")
                    .build(),
                new Transcript(
                    "abc-1",
                    Arm.FLAT,
                    Optional.empty(),
                    10,
                    List.of(),
                    0,
                    new Outcome(Ending.ANSWERED, List.of("check#a", "check#c"), Optional.empty()),
                    new Usage(0, 0)));

    assertThat(score).extracting(Score::accuracy).isEqualTo(new Accuracy(0.5, 0.5, 0.5, false));
  }

  @Test
  void nothingNamedOnCaseWithGoldScoresRecallZeroAndPrecisionZero() {
    Score score =
        new Scorer()
            .score(
                new TestCaseBuilder().gold(CaseClass.SINGLE, "check#a").build(),
                new Transcript(
                    "abc-1",
                    Arm.FLAT,
                    Optional.empty(),
                    10,
                    List.of(),
                    1,
                    new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
                    new Usage(0, 0)));

    assertThat(score).extracting(Score::accuracy).isEqualTo(new Accuracy(0, 0, 0, true));
  }

  @Test
  void controlRunNamingOneRequirementIsScoredAsNotAbstained() {
    Score score =
        new Scorer()
            .score(
                new Case(
                    "abc-1",
                    "Which rule holds for secrets?",
                    List.of(),
                    CaseClass.CONTROL,
                    Optional.empty(),
                    Optional.of("no requirement covers secrets"),
                    new Origin(Optional.empty(), Optional.empty(), true)),
                new Transcript(
                    "abc-1",
                    Arm.FLAT,
                    Optional.empty(),
                    10,
                    List.of(),
                    1,
                    new Outcome(Ending.ANSWERED, List.of("check#a"), Optional.empty()),
                    new Usage(0, 0)));

    assertThat(score)
        .extracting(Score::control, Score::accuracy)
        .containsExactly(true, new Accuracy(0, 0, 0, false));
  }

  @Test
  void controlRunEndingStalledIsScoredAsNotAbstained() {
    Score score =
        new Scorer()
            .score(
                new TestCaseBuilder().gold(CaseClass.CONTROL).build(),
                new Transcript(
                    "abc-1",
                    Arm.FLAT,
                    Optional.empty(),
                    10,
                    List.of(),
                    0,
                    new Outcome(Ending.STALLED, List.of(), Optional.empty()),
                    new Usage(0, 0)));

    assertThat(score.accuracy().abstained()).isFalse();
  }

  @Test
  void tokensBeforeTheFirstGoldCountTheContextAndEveryAnswerUpToTheOneOpeningIt() {
    Score score =
        new Scorer()
            .score(
                new TestCaseBuilder().gold(CaseClass.SINGLE, "check#a").build(),
                new Transcript(
                    "abc-1",
                    Arm.FLAT,
                    Optional.empty(),
                    10,
                    List.of(
                        new Step(
                            new ToolCall("c1", "open", Map.of("id", "check#b")),
                            20,
                            List.of("check#b"),
                            false,
                            false),
                        new Step(
                            new ToolCall("c2", "open", Map.of("id", "check#a")),
                            30,
                            List.of("check#a"),
                            false,
                            false),
                        new Step(
                            new ToolCall("c3", "open", Map.of("id", "check#c")),
                            40,
                            List.of("check#c"),
                            false,
                            false),
                        new Step(
                            new ToolCall("c4", "open", Map.of("id", "check#a")),
                            30,
                            List.of("check#a"),
                            false,
                            false)),
                    4,
                    new Outcome(Ending.ANSWERED, List.of("check#a"), Optional.empty()),
                    new Usage(0, 0)));

    assertThat(score)
        .extracting(Score::effort)
        .isEqualTo(new Effort(130, OptionalInt.of(60), 4, 1.0 / 3, 0, true));
  }

  @Test
  void runOpeningNoGoldHasNoTokensBeforeTheFirstGoldAndGoldShareZero() {
    Score score =
        new Scorer()
            .score(
                new TestCaseBuilder().gold(CaseClass.SINGLE, "check#a").build(),
                new Transcript(
                    "abc-1",
                    Arm.FLAT,
                    Optional.empty(),
                    10,
                    List.of(),
                    0,
                    new Outcome(Ending.ANSWERED, List.of("check#a"), Optional.empty()),
                    new Usage(0, 0)));

    assertThat(score)
        .extracting(Score::effort, Score::accuracy)
        .containsExactly(
            new Effort(10, OptionalInt.empty(), 0, 0, 0, false), new Accuracy(1, 1, 1, false));
  }

  @Property
  boolean oneTranscriptScoredTwiceGivesEqualScores(
      @ForAll List<String> gold, @ForAll List<String> named, @ForAll int context) {
    Case asked =
        new Case(
            "abc-1",
            "Which rule holds?",
            gold,
            CaseClass.SEVERAL,
            Optional.of("nav"),
            Optional.empty(),
            new Origin(Optional.empty(), Optional.empty(), true));
    Transcript run =
        new Transcript(
            "abc-1",
            Arm.FLAT,
            Optional.empty(),
            context,
            List.of(new Step(new ToolCall("c1", "open", Map.of()), 5, named, false, false)),
            1,
            new Outcome(Ending.ANSWERED, named, Optional.empty()),
            new Usage(0, 0));

    return new Scorer().score(asked, run).equals(new Scorer().score(asked, run));
  }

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

  @Test
  void pricedCacheWriteOneAndOneQuarterAndReadOneTenthBillTheTokensAsThreeThousandOneHundred() {
    Transcript run =
        new Transcript(
            "abc-1",
            Arm.FLAT,
            Optional.empty(),
            0,
            List.of(),
            0,
            new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
            new Usage(100, 0, 2000, 5000));

    assertThat(
            new Scorer()
                .billed(
                    run,
                    new Spending(
                        OptionalDouble.of(1),
                        OptionalDouble.of(1),
                        OptionalDouble.empty(),
                        OptionalDouble.empty(),
                        OptionalDouble.of(1.25),
                        OptionalDouble.of(0.1))))
        .isEqualTo(3100.0);
  }

  @Test
  void withoutCachePriceKeysBilledEqualsEveryInputToken() {
    Transcript run =
        new Transcript(
            "abc-1",
            Arm.FLAT,
            Optional.empty(),
            0,
            List.of(),
            0,
            new Outcome(Ending.ANSWERED, List.of(), Optional.empty()),
            new Usage(100, 0, 2000, 5000));

    assertThat(
            new Scorer()
                .billed(
                    run,
                    new Spending(
                        OptionalDouble.of(1),
                        OptionalDouble.of(1),
                        OptionalDouble.empty(),
                        OptionalDouble.empty())))
        .isEqualTo(7100.0);
  }
}
