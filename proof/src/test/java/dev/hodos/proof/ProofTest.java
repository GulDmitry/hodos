package dev.hodos.proof;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.finding.Mutant;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.TestRun;
import dev.hodos.core.port.TestRun.Ending;
import dev.hodos.core.port.TestRun.Report;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProofTest {

  private final Mutant stored =
      new Mutant(
          "cart/spec.md#scenario:holding",
          """
          #### Scenario: Holding
          - **WHEN** an order is added
          - **THEN** the cart holds it\
          """,
          "own");

  private final FakeSpecTree tree =
      new FakeSpecTree(
          new TestGraphBuilder()
              .node("cart/spec.md#requirement:hold", NodeKind.REQUIREMENT, "cart/spec.md", 1, 5)
              .node(stored.scenario(), NodeKind.SCENARIO, "cart/spec.md", 3, 5)
              .node("cart/spec.md#requirement:ship", NodeKind.REQUIREMENT, "cart/spec.md", 6, 8)
              .node("cart/spec.md#scenario:shipping", NodeKind.SCENARIO, "cart/spec.md", 7, 8)
              .node("#code:Cart", NodeKind.CODE_SYMBOL, "src/Cart.java", 1, 3)
              .node("CartTest#holds", NodeKind.TEST, "src/CartTest.java", 1, 1)
              .edge("cart/spec.md#requirement:hold", EdgeKind.MENTIONS, "#code:Cart")
              .edge("CartTest#holds", EdgeKind.TESTS, stored.scenario())
              .edge("CartTest#ships", EdgeKind.TESTS, "cart/spec.md#scenario:shipping")
              .build(),
          Map.of(
              "cart/spec.md",
              """
              ### Requirement: Hold
              The cart SHALL hold orders, `Cart`.
              """
                  + stored.text()
                  + """

                  ### Requirement: Ship
                  #### Scenario: Shipping
                  - **THEN** it ships
                  """,
              "src/Cart.java",
              "class Cart {}\n"));

  private final Report green =
      new Report(
          Ending.RAN,
          List.of(
              new TestRun.Result("CartTest#holds", false),
              new TestRun.Result("CartTest#ships", false)));

  private final FakeTestRun runs =
      new FakeTestRun(
          Map.of(
              "survives", List.of("src/Cart.java"),
              "other", List.of("src/Cart.java"),
              "own", List.of("src/Cart.java"),
              "broken", List.of("src/Cart.java")),
          Map.of(
              "",
              green,
              "survives",
              green,
              "other",
              new Report(Ending.RAN, List.of(new TestRun.Result("CartTest#ships", true))),
              "own",
              new Report(Ending.RAN, List.of(new TestRun.Result("CartTest#holds", true))),
              "broken",
              new Report(Ending.NOT_COMPILED, List.of())));

  @Test
  void mutantSurvivingEveryTestGivesTheVerdictUnpinned() {
    FakeModel model = new FakeModel("survives");

    Proof.Result result = new Proof(model, runs, Duration.ofMinutes(10)).run(tree, List.of());

    assertThat(result.judged())
        .singleElement()
        .extracting(Proof.Judged::verdict)
        .isEqualTo(Verdict.UNPINNED);
    assertThat(model.asked()).singleElement().asString().contains(stored.text(), "class Cart {}");
    assertThat(result.planned()).isOne();
  }

  @Test
  void mutantKilledOnlyByTestTaggedForAnotherScenarioGivesMislinked() {
    Proof.Result result =
        new Proof(new FakeModel("other"), runs, Duration.ofMinutes(10)).run(tree, List.of());

    assertThat(result.judged())
        .singleElement()
        .extracting(Proof.Judged::verdict, Proof.Judged::failed)
        .containsExactly(Verdict.MISLINKED, List.of("CartTest#ships"));
  }

  @Test
  void mutantThatDoesNotCompileGivesInconclusive() {
    Proof.Result result =
        new Proof(new FakeModel("broken"), runs, Duration.ofMinutes(10)).run(tree, List.of());

    assertThat(result.judged())
        .singleElement()
        .extracting(Proof.Judged::verdict, Proof.Judged::why)
        .containsExactly(Verdict.INCONCLUSIVE, "the mutant does not compile");
  }

  @ParameterizedTest
  @CsvSource({
    "NOT_APPLIED, the mutant does not apply",
    "TIMED_OUT, the tests ran past `proof.time-limit`"
  })
  void mutantThatDoesNotApplyOrRunsPastTheTimeLimitGivesInconclusive(Ending ending, String why) {
    Proof.Result result =
        new Proof(
                new FakeModel("mutant"),
                new FakeTestRun(
                    Map.of("mutant", List.of("src/Cart.java")),
                    Map.of("", green, "mutant", new Report(ending, List.of()))),
                Duration.ofMinutes(10))
            .run(tree, List.of());

    assertThat(result.judged())
        .singleElement()
        .extracting(Proof.Judged::verdict, Proof.Judged::why)
        .containsExactly(Verdict.INCONCLUSIVE, why);
  }

  @Test
  void mutantKilledByItsOwnScenariosTestGivesPinned() {
    Proof.Result result =
        new Proof(new FakeModel("```diff\nown\n```"), runs, Duration.ofMinutes(10))
            .run(tree, List.of());

    assertThat(result.judged())
        .singleElement()
        .extracting(judged -> judged.scenario().id().value(), Proof.Judged::verdict)
        .containsExactly(stored.scenario(), Verdict.PINNED);
  }

  @Test
  void storedMutantOfUnchangedScenarioRunsAndNoModelIsCalled() {
    Proof.Result result =
        new Proof(new FakeModel(), runs, Duration.ofMinutes(10)).run(tree, List.of(stored));

    assertThat(result.judged()).singleElement().extracting(Proof.Judged::mutant).isEqualTo(stored);
  }

  @Test
  void storedMutantOfScenarioWhoseTextChangedIsWrittenAgainByTheModel() {
    Proof.Result result =
        new Proof(new FakeModel("own"), runs, Duration.ofMinutes(10))
            .run(
                tree, List.of(new Mutant(stored.scenario(), "#### Scenario: Holding", "survives")));

    assertThat(result.judged()).singleElement().extracting(Proof.Judged::mutant).isEqualTo(stored);
  }

  @Test
  void diffChangingTestFileIsRefusedAsInconclusiveAndRunsNoTest() {
    FakeTestRun runs =
        new FakeTestRun(
            Map.of("test", List.of("src/Cart.java", "src/CartTest.java")), Map.of("", green));

    Proof.Result result =
        new Proof(new FakeModel("test"), runs, Duration.ofMinutes(10)).run(tree, List.of());

    assertThat(result.judged())
        .singleElement()
        .extracting(Proof.Judged::verdict)
        .isEqualTo(Verdict.INCONCLUSIVE);
    assertThat(runs.ran()).containsExactly("");
  }

  @ParameterizedTest
  @CsvSource({"RAN, true, `CartTest#holds`", "NOT_COMPILED, false, do not compile"})
  void testFailingOrNotCompilingOnUnmutatedCopyStopsTheRunBeforeAnyModelCall(
      Ending ending, boolean failed, String named) {
    FakeModel model = new FakeModel();
    Proof proof =
        new Proof(
            model,
            new FakeTestRun(
                Map.of(),
                Map.of(
                    "", new Report(ending, List.of(new TestRun.Result("CartTest#holds", failed))))),
            Duration.ofMinutes(10));

    assertThatThrownBy(() -> proof.run(tree, List.of()))
        .isInstanceOf(ProofException.class)
        .hasMessageContaining(named);
    assertThat(model.asked()).isEmpty();
  }

  @Nested
  class Scope {

    @Test
    void scenarioIsMutatedOnlyInTheCodeItsRequirementMentionsOutsideTestFiles() {
      FakeSpecTree tree =
          new FakeSpecTree(
              new TestGraphBuilder()
                  .node("cart/spec.md#requirement:hold", NodeKind.REQUIREMENT, "cart/spec.md", 1, 5)
                  .node("cart/spec.md#scenario:holding", NodeKind.SCENARIO, "cart/spec.md", 2, 3)
                  .node(
                      "other/spec.md#requirement:wide", NodeKind.REQUIREMENT, "other/spec.md", 2, 9)
                  .node("cart/spec.md#requirement:ship", NodeKind.REQUIREMENT, "cart/spec.md", 6, 8)
                  .node("#code:Cart", NodeKind.CODE_SYMBOL, "src/Cart.java", 1, 3)
                  .node("#code:Ship", NodeKind.CODE_SYMBOL, "src/Ship.java", 1, 3)
                  .node("#code:Other", NodeKind.CODE_SYMBOL, "src/Other.java", 1, 3)
                  .node("#code:Helper", NodeKind.CODE_SYMBOL, "src/CartTest.java", 1, 3)
                  .node("cart/notes.md#intro", NodeKind.SECTION, "cart/notes.md", 1, 3)
                  .node("CartTest#holds", NodeKind.TEST, "src/CartTest.java", 1, 1)
                  .edge("cart/spec.md#requirement:hold", EdgeKind.MENTIONS, "#code:Cart")
                  .edge("cart/spec.md#requirement:hold", EdgeKind.MENTIONS, "#code:Helper")
                  .edge("cart/spec.md#requirement:hold", EdgeKind.MENTIONS, "cart/notes.md#intro")
                  .edge("cart/spec.md#requirement:hold", EdgeKind.LINKS, "#code:Other")
                  .edge("cart/spec.md#requirement:ship", EdgeKind.MENTIONS, "#code:Ship")
                  .build(),
              Map.of(
                  "cart/spec.md", new TestSpecBuilder().holdingScenarios(),
                  "src/Cart.java", "class Cart {}\n",
                  "src/Ship.java", "class Ship {}\n",
                  "src/Other.java", "class Other {}\n",
                  "src/CartTest.java", "class CartTest {}\n",
                  "cart/notes.md", "notes\n"));
      FakeModel model = new FakeModel("survives");
      Report green = new Report(Ending.RAN, List.of(new TestRun.Result("CartTest#holds", false)));

      Proof.Result result =
          new Proof(
                  model,
                  new FakeTestRun(
                      Map.of("survives", List.of("src/Cart.java")),
                      Map.of("", green, "survives", green)),
                  Duration.ofMinutes(10))
              .run(tree, List.of());

      assertThat(result.judged())
          .singleElement()
          .extracting(Proof.Judged::verdict, Proof.Judged::why)
          .containsExactly(Verdict.UNPINNED, "no test fails");
      assertThat(model.asked())
          .singleElement()
          .asString()
          .contains("File `src/Cart.java`")
          .doesNotContain("Ship.java", "Other.java", "CartTest.java", "notes.md");
    }

    @Test
    void scenarioOfOneRequirementStartingOnTheSameLineIsMutatedAndTheInnermostRequirementIsRead() {
      FakeSpecTree tree =
          new FakeSpecTree(
              new TestGraphBuilder()
                  .node(
                      "cart/spec.md#requirement:a-outer",
                      NodeKind.REQUIREMENT,
                      "cart/spec.md",
                      1,
                      9)
                  .node(
                      "cart/spec.md#requirement:b-inner",
                      NodeKind.REQUIREMENT,
                      "cart/spec.md",
                      2,
                      5)
                  .node("cart/spec.md#scenario:holding", NodeKind.SCENARIO, "cart/spec.md", 2, 5)
                  .node("#code:Cart", NodeKind.CODE_SYMBOL, "src/Cart.java", 1, 3)
                  .edge("cart/spec.md#requirement:b-inner", EdgeKind.MENTIONS, "#code:Cart")
                  .build(),
              Map.of(
                  "cart/spec.md",
                  new TestSpecBuilder().holdingScenarios(),
                  "src/Cart.java",
                  "class Cart {}\n"));
      Report green = new Report(Ending.RAN, List.of());

      Proof.Result result =
          new Proof(
                  new FakeModel("survives"),
                  new FakeTestRun(
                      Map.of("survives", List.of("src/Cart.java")),
                      Map.of("", green, "survives", green)),
                  Duration.ofMinutes(10))
              .run(tree, List.of());

      assertThat(result.judged()).hasSize(1);
    }

    @Test
    void testThatOnlyMentionsOneScenarioDoesNotPinIt() {
      FakeSpecTree tree =
          new FakeSpecTree(
              new TestGraphBuilder()
                  .node("cart/spec.md#requirement:hold", NodeKind.REQUIREMENT, "cart/spec.md", 1, 5)
                  .node("cart/spec.md#scenario:holding", NodeKind.SCENARIO, "cart/spec.md", 2, 3)
                  .node("#code:Cart", NodeKind.CODE_SYMBOL, "src/Cart.java", 1, 3)
                  .edge("cart/spec.md#requirement:hold", EdgeKind.MENTIONS, "#code:Cart")
                  .edge("CartTest#reads", EdgeKind.MENTIONS, "cart/spec.md#scenario:holding")
                  .build(),
              Map.of(
                  "cart/spec.md",
                  new TestSpecBuilder().holdingScenarios(),
                  "src/Cart.java",
                  "class Cart {}\n"));
      Report failing = new Report(Ending.RAN, List.of(new TestRun.Result("CartTest#reads", true)));

      Proof.Result result =
          new Proof(
                  new FakeModel("mutant"),
                  new FakeTestRun(
                      Map.of("mutant", List.of("src/Cart.java")),
                      Map.of("", new Report(Ending.RAN, List.of()), "mutant", failing)),
                  Duration.ofMinutes(10))
              .run(tree, List.of());

      assertThat(result.judged())
          .singleElement()
          .extracting(Proof.Judged::verdict)
          .isEqualTo(Verdict.MISLINKED);
    }
  }
}
