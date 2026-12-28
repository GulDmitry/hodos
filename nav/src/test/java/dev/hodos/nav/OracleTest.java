package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Outcome;
import dev.hodos.core.nav.Transcript;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Prompt;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OracleTest {

  @Test
  void oracleArmOpensEachGoldThenNamesItAndScoresRecallOneAndPrecisionOne() {
    Case asked =
        new TestCaseBuilder()
            .task("Which rules hold for links and anchors?")
            .gold(
                CaseClass.SEVERAL,
                "check#requirement:links-resolve",
                "check#requirement:anchors-resolve")
            .build();

    Transcript run =
        new TestRunBuilder()
            .arm(Arm.ORACLE, new TestCorpusBuilder().corpus(Optional.empty(), 8000))
            .run(new Oracle(List.of(asked)), asked)
            .getFirst();

    assertThat(new Scorer().score(asked, run))
        .extracting(
            score -> score.accuracy().recall(),
            score -> score.accuracy().precision(),
            score -> score.effort().goldShare(),
            score -> score.effort().hops())
        .containsExactly(1.0, 1.0, 1.0, 2);
  }

  @Test
  void oracleOnControlNamesNothing() {
    Case asked =
        new TestCaseBuilder()
            .id("abc-2")
            .task("Which rule holds for secrets?")
            .gold(CaseClass.CONTROL)
            .build();

    Transcript run =
        new TestRunBuilder()
            .arm(Arm.ORACLE, new TestCorpusBuilder().corpus(Optional.empty(), 8000))
            .run(new Oracle(List.of(asked)), asked)
            .getFirst();

    assertThat(run)
        .extracting(Transcript::outcome, Transcript::hops)
        .containsExactly(new Outcome(Ending.ANSWERED, List.of(), Optional.empty()), 0);
  }

  @Test
  void twoCasesOfOneTaskWithOtherGoldFailNamingBoth() {
    List<Case> cases =
        List.of(
            new TestCaseBuilder().build(),
            new TestCaseBuilder()
                .id("abc-2")
                .gold(CaseClass.SINGLE, "check#requirement:anchors-resolve")
                .build());

    assertThatThrownBy(() -> new Oracle(cases))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "the oracle cannot tell apart the cases `abc-1`, `abc-2`: one task, other gold");
  }

  @Test
  void taskOfNoCaseFailsTheCallNamingIt() {
    Oracle oracle = new Oracle(List.of());

    assertThatThrownBy(() ->
            oracle.next(
                new Conversation("", List.of(new Prompt("Which rule holds?")), List.of()),
                Duration.ofMinutes(10)))
        .isInstanceOf(ModelException.class)
        .hasMessage("the oracle holds no case with the task `Which rule holds?`");
  }
}
