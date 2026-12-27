package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Ending;
import dev.hodos.core.nav.Ran;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.Turn;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class BenchTest {

  @Test
  void twoArmsOverCasesOfTwoRepositoriesAndThreeSeedsReportEachArmsMeansAndOnePairedDifference() {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.empty(), 8000);
    Turn gold =
        new Turn(
            "",
            List.of(new ToolCall("1", "answer", Map.of("ids", "check#requirement:links-resolve"))),
            0,
            0);
    Turn none = new Turn("", List.of(new ToolCall("1", "answer", Map.of())), 0, 0);
    Case one = new TestCaseBuilder().id("abc-1").corpus("one").build();
    Case two = new TestCaseBuilder().id("abc-2").task("Which rule?").corpus("two").build();
    List<Benched> trees =
        List.of(
            new Benched(
                "one",
                List.of(
                    new ArmTools(ArmSpec.of(Arm.FLAT), List.of(corpus)),
                    new ArmTools(ArmSpec.of(Arm.ORACLE), List.of(corpus)))),
            new Benched(
                "two",
                List.of(
                    new ArmTools(ArmSpec.of(Arm.FLAT), List.of(corpus)),
                    new ArmTools(ArmSpec.of(Arm.ORACLE), List.of(corpus)))));

    BenchReport report =
        new TestBenchBuilder()
            .turns(gold, gold, gold, gold, none, none)
            .build()
            .run(trees, List.of(one, two), 3, new FakeRuns(), _ -> {});

    assertThat(report.text())
        .contains("flat: recall 0.67, precision 0.67, f1 0.67")
        .contains("oracle: recall 1.00, precision 1.00, f1 1.00")
        .contains(
            "oracle - flat: f1 0.33, clustered error 0.33, 95% from -3.90 to 4.57 over 2 clusters,"
                + " few clusters");
  }

  @Test
  void caseOfOneRepositoryRunOnTreeOfAnotherIsScoredAsControl() {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.empty(), 8000);
    Case other = new TestCaseBuilder().corpus("two").build();

    BenchReport report =
        new TestBenchBuilder()
            .build()
            .run(
                List.of(
                    new Benched(
                        "one", List.of(new ArmTools(ArmSpec.of(Arm.ORACLE), List.of(corpus))))),
                List.of(other),
                3,
                new FakeRuns(),
                _ -> {});

    assertThat(report.runs())
        .extracting(ran -> ran.score().control(), ran -> ran.score().accuracy().abstained())
        .containsOnly(tuple(true, true))
        .hasSize(3);
  }

  @Test
  void runsReachTheLogInTheOrderOfCaseArmAndSeed() {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.empty(), 8000);
    Turn none = new Turn("", List.of(new ToolCall("1", "answer", Map.of())), 0, 0);
    List<Ran> logged = new ArrayList<>();

    new TestBenchBuilder()
        .turns(none, none, none, none, none, none)
        .build()
        .run(
            List.of(
                new Benched(
                    "one",
                    List.of(
                        new ArmTools(ArmSpec.of(Arm.FLAT), List.of(corpus)),
                        new ArmTools(ArmSpec.of(Arm.ORACLE), List.of(corpus))))),
            List.of(
                new TestCaseBuilder().id("abc-1").build(),
                new TestCaseBuilder().id("abc-2").build()),
            3,
            new FakeRuns(),
            logged::add);

    assertThat(logged)
        .extracting(ran -> ran.asked().id(), ran -> ran.transcript().arm(), Ran::seed)
        .containsExactly(
            tuple("abc-1", Arm.FLAT, 1),
            tuple("abc-1", Arm.FLAT, 2),
            tuple("abc-1", Arm.FLAT, 3),
            tuple("abc-1", Arm.ORACLE, 1),
            tuple("abc-1", Arm.ORACLE, 2),
            tuple("abc-1", Arm.ORACLE, 3),
            tuple("abc-2", Arm.FLAT, 1),
            tuple("abc-2", Arm.FLAT, 2),
            tuple("abc-2", Arm.FLAT, 3),
            tuple("abc-2", Arm.ORACLE, 1),
            tuple("abc-2", Arm.ORACLE, 2),
            tuple("abc-2", Arm.ORACLE, 3));
  }

  @Test
  void runPassingTheSpendCeilingKeepsItsTranscriptAndStopsTheRunsStillQueued() {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.empty(), 8000);
    Turn costly = new Turn("", List.of(), 1_000_000, 0);
    List<Ran> logged = new ArrayList<>();
    Bench bench =
        new TestBenchBuilder()
            .turns(costly)
            .spending(
                new Spending(
                    OptionalDouble.of(1),
                    OptionalDouble.of(1),
                    OptionalDouble.empty(),
                    OptionalDouble.of(0.5)))
            .build();

    assertThatThrownBy(() ->
            bench.run(
                List.of(
                    new Benched(
                        "one", List.of(new ArmTools(ArmSpec.of(Arm.FLAT), List.of(corpus))))),
                List.of(new TestCaseBuilder().build()),
                3,
                new FakeRuns(),
                logged::add))
        .isInstanceOf(SpendException.class)
        .hasMessage("the run has cost 1.0000, past the key `nav.ceiling.run` of 0.5000");
    assertThat(logged)
        .extracting(ran -> ran.transcript().outcome().ending())
        .containsExactly(Ending.MODEL_FAILURE);
  }

  @Test
  void caseNamingRequirementItsTreeDoesNotHoldEndsTheBenchBeforeAnyRun() {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.empty(), 8000);
    List<Ran> logged = new ArrayList<>();
    Bench bench = new TestBenchBuilder().build();

    List<Case> cases =
        List.of(
            new TestCaseBuilder().id("abc-1").build(),
            new TestCaseBuilder()
                .id("abc-2")
                .task("Which rule holds for anchors?")
                .gold(CaseClass.SINGLE, "check#requirement:gone")
                .build());

    assertThatThrownBy(() ->
            bench.run(
                List.of(
                    new Benched(
                        "one", List.of(new ArmTools(ArmSpec.of(Arm.ORACLE), List.of(corpus))))),
                cases,
                3,
                new FakeRuns(),
                logged::add))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "case `abc-2` names the requirement `check#requirement:gone`, which the tree does not"
                + " hold");
    assertThat(logged).isEmpty();
  }

  @Test
  void caseIsCheckedOnlyAgainstTheTreeOfItsOwnRepository() {
    Corpus one = new TestCorpusBuilder().corpus(Optional.empty(), 8000);
    Corpus two =
        new TestCorpusBuilder()
            .page("specs/links/spec.md", "# links Specification\n")
            .corpus(Optional.empty(), 8000);

    BenchReport report =
        new TestBenchBuilder()
            .build()
            .run(
                List.of(
                    new Benched("one", List.of(new ArmTools(ArmSpec.of(Arm.ORACLE), List.of(one)))),
                    new Benched(
                        "two", List.of(new ArmTools(ArmSpec.of(Arm.ORACLE), List.of(two))))),
                List.of(
                    new TestCaseBuilder()
                        .gold(CaseClass.SINGLE, "specs/links/spec.md")
                        .corpus("two")
                        .build()),
                3,
                new FakeRuns(),
                _ -> {});

    assertThat(report.runs()).extracting(Ran::corpus).containsExactly("two", "two", "two");
  }

  @Test
  void benchOverTwoLayersArmRunsItAndScoresAgainstTheSameGold() {
    Corpus corpus =
        new TestCorpusBuilder()
            .rule("business/billing/spec.md", "billing#requirement:rule")
            .rule("infrastructure/gateway/spec.md", "gateway#requirement:rule")
            .corpus(Optional.empty(), 8000);
    Turn gold =
        new Turn(
            "",
            List.of(new ToolCall("1", "answer", Map.of("ids", "check#requirement:links-resolve"))),
            0,
            0);
    Case one = new TestCaseBuilder().id("abc-1").corpus("one").build();

    BenchReport report =
        new TestBenchBuilder()
            .turns(gold, gold, gold)
            .build()
            .run(
                List.of(
                    new Benched(
                        "one", List.of(new ArmTools(ArmSpec.of(Arm.TWO_LAYERS), List.of(corpus))))),
                List.of(one),
                3,
                new FakeRuns(),
                _ -> {});

    assertThat(report.text()).contains("two-layers: recall 1.00, precision 1.00, f1 1.00");
  }
}
