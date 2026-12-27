package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Gating;
import dev.hodos.core.config.Meaning;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.finding.Precision;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ModelCheckTest {

  private final FakeSpecTree tree =
      new FakeSpecTree(
          new TestGraphBuilder()
              .node(new CanonicalId("cart#cart"), NodeKind.SECTION, new Span("cart/spec.md", 1, 4))
              .node(
                  new CanonicalId("cart#requirement:hold"),
                  NodeKind.REQUIREMENT,
                  new Span("cart/spec.md", 1, 2))
              .node(
                  new CanonicalId("cart#requirement:pay"),
                  NodeKind.REQUIREMENT,
                  new Span("cart/spec.md", 3, 4))
              .node(
                  new CanonicalId("cart#requirement:ship"),
                  NodeKind.REQUIREMENT,
                  new Span("cart/spec.md", 5, 6))
              .mention("cart#requirement:hold", 2, "#term:order")
              .mention("cart#requirement:hold", 2, "#term:open")
              .mention("cart#requirement:pay", 4, "#term:order")
              .mention("cart#requirement:pay", 4, "#term:open")
              .mention("cart#requirement:ship", 6, "#term:order")
              .edge(
                  new Edge(
                      new CanonicalId("cart#requirement:ship"),
                      EdgeKind.MENTIONS,
                      new CanonicalId("#term:open"),
                      new Span("cart/spec.md", 6, 6),
                      "open",
                      "open",
                      false,
                      Collections.emptySortedMap()))
              .build(),
          Set.of(),
          Set.of(NodeKind.REQUIREMENT),
          Map.of(),
          Map.of(
              "cart/spec.md",
              """
              ### Requirement: Hold
              The cart SHALL hold 3 `open` orders.
              ### Requirement: Pay
              Payment SHALL move `open` orders to `paid`.
              ### Requirement: Ship
              Shipping SHALL take orders.
              """));

  @Test
  void checkSetGatingUnderItsFloorExitsTwoNamingTheCheckThePrecisionAndTheFloor() {
    ModelCheck check =
        new ModelCheck(
            new FakeModel(),
            Duration.ofMinutes(10),
            new ModelCheck.Calibration(
                "m",
                new Meaning(0.9),
                Gating.of("meaning"),
                List.of(new Precision("m", "1", 0.8, 0.62))));

    assertThatThrownBy(() -> check.run(tree, List.of()))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            "the check `meaning` is set gating, and its stored precision 0.62 for the model `m`"
                + " and prompt 1 is under the floor 0.9");
  }

  @ParameterizedTest
  @CsvSource({"m, 0, 0.95, true", "n, 1, 0.95, true", "m, 1, 0.9, false"})
  void storedPrecisionOfAnotherModelOrPromptRunsAsAdvisoryAndOneAtTheFloorGates(
      String model, String prompt, double precision, boolean advisory) {
    ModelCheck check =
        new ModelCheck(
            new FakeModel("contradiction: the cart holds what payment moves"),
            Duration.ofMinutes(10),
            new ModelCheck.Calibration(
                "m",
                new Meaning(0.9),
                Gating.of("meaning"),
                List.of(new Precision(model, prompt, 0.8, precision))));

    assertThat(check.run(tree, List.of()).findings())
        .extracting(Finding::advisory)
        .containsExactly(advisory);
  }

  @Test
  void pairSharingFewerThanTwoResolvedNodesIsNotSentToTheModel() {
    FakeModel model = new FakeModel("none");

    new ModelCheck(
            model,
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()))
        .run(tree, List.of());

    assertThat(model.asked())
        .containsExactly(
            """
            First requirement, `cart#requirement:hold`:
            ### Requirement: Hold
            The cart SHALL hold 3 `open` orders.

            Second requirement, `cart#requirement:pay`:
            ### Requirement: Pay
            Payment SHALL move `open` orders to `paid`.\
            """);
  }

  @ParameterizedTest
  @CsvSource({"duplicates, 1", "outcomes, 2"})
  void pairDuplicatesOrOutcomesGateReportedIsNotSentToTheModel(String gate, int line) {
    FakeModel model = new FakeModel();

    new ModelCheck(
            model,
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()))
        .run(
            tree,
            List.of(
                new Finding(
                    gate,
                    "cart/spec.md",
                    line,
                    "requirements `cart#requirement:hold`, `cart#requirement:pay` state the same"
                        + " clauses")));

    assertThat(model.asked()).isEmpty();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "links | cart/spec.md | 1 | `cart#requirement:hold`, `cart#requirement:pay`",
        "duplicates | other/spec.md | 1 | `cart#requirement:hold`, `cart#requirement:pay`",
        "duplicates | cart/spec.md | 5 | `cart#requirement:hold`, `cart#requirement:pay`",
        "duplicates | cart/spec.md | 1 | `cart#requirement:hold`"
      })
  void findingOfAnotherGateOrNotAtOneOfThePairNamingTheOtherStillSendsItToTheModel(
      String gate, String path, int line, String named) {
    FakeModel model = new FakeModel("none");

    new ModelCheck(
            model,
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()))
        .run(tree, List.of(new Finding(gate, path, line, "requirements " + named + " clash")));

    assertThat(model.asked()).hasSize(1);
  }

  @Test
  void pairSayingShallAndShallNotOnTheSameTargetsIsReportedWithoutOneCall() {
    FakeSpecTree negated =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("cart#requirement:hold"),
                    NodeKind.REQUIREMENT,
                    new Span("cart/spec.md", 1, 2))
                .node(
                    new CanonicalId("cart#requirement:drop"),
                    NodeKind.REQUIREMENT,
                    new Span("cart/spec.md", 3, 4))
                .mention("cart#requirement:hold", 2, "#term:order")
                .mention("cart#requirement:hold", 2, "#term:open")
                .mention("cart#requirement:drop", 4, "#term:order")
                .mention("cart#requirement:drop", 4, "#term:open")
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(
                "cart/spec.md",
                """
                ### Requirement: Hold
                The cart SHALL hold `open` orders.
                ### Requirement: Drop
                The cart SHALL NOT hold `open` orders.
                """));
    FakeModel model = new FakeModel();

    List<Finding> found =
        new ModelCheck(
                model,
                Duration.ofMinutes(10),
                new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()))
            .run(negated, List.of())
            .findings();

    assertThat(model.asked()).isEmpty();
    assertThat(found)
        .extracting(Finding::message)
        .containsExactly(
            "requirements `cart#requirement:drop` and `cart#requirement:hold` contradict: one says"
                + " SHALL, the other SHALL NOT, on the same clause");
  }

  @Test
  void pairSayingShallAndShallNotAboutOtherWordsOnTheSameTargetsGoesToTheModel() {
    FakeSpecTree negated =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("cart#requirement:hold"),
                    NodeKind.REQUIREMENT,
                    new Span("cart/spec.md", 1, 2))
                .node(
                    new CanonicalId("cart#requirement:drop"),
                    NodeKind.REQUIREMENT,
                    new Span("cart/spec.md", 3, 4))
                .mention("cart#requirement:hold", 2, "#term:order")
                .mention("cart#requirement:hold", 2, "#term:open")
                .mention("cart#requirement:drop", 4, "#term:order")
                .mention("cart#requirement:drop", 4, "#term:open")
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(
                "cart/spec.md",
                """
                ### Requirement: Hold
                The cart SHALL hold `open` orders.
                ### Requirement: Drop
                The cart SHALL NOT delete `open` orders.
                """));
    FakeModel model = new FakeModel("none");

    List<Finding> found =
        new ModelCheck(
                model,
                Duration.ofMinutes(10),
                new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()))
            .run(negated, List.of())
            .findings();

    assertThat(model.asked()).hasSize(1);
    assertThat(found).isEmpty();
  }

  @Test
  void pairDecidedByTheShallRuleIsAdvisoryEvenWhenTheCheckGates() {
    FakeSpecTree negated =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("cart#requirement:hold"),
                    NodeKind.REQUIREMENT,
                    new Span("cart/spec.md", 1, 2))
                .node(
                    new CanonicalId("cart#requirement:drop"),
                    NodeKind.REQUIREMENT,
                    new Span("cart/spec.md", 3, 4))
                .mention("cart#requirement:hold", 2, "#term:order")
                .mention("cart#requirement:hold", 2, "#term:open")
                .mention("cart#requirement:drop", 4, "#term:order")
                .mention("cart#requirement:drop", 4, "#term:open")
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(
                "cart/spec.md",
                """
                ### Requirement: Hold
                The cart SHALL hold `open` orders.
                ### Requirement: Drop
                The cart SHALL NOT hold `open` orders.
                """));
    FakeModel model = new FakeModel();

    List<Finding> found =
        new ModelCheck(
                model,
                Duration.ofMinutes(10),
                new ModelCheck.Calibration(
                    "m",
                    new Meaning(0.9),
                    Gating.of("meaning"),
                    List.of(new Precision("m", "1", 0.8, 0.95))))
            .run(negated, List.of())
            .findings();

    assertThat(model.asked()).isEmpty();
    assertThat(found).extracting(Finding::advisory).containsExactly(true);
  }

  @Test
  void requirementNamingTheNodesOfAnotherIsNotPairedWithItByThoseLinks() {
    FakeSpecTree linked =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("a#requirement:hold"),
                    NodeKind.REQUIREMENT,
                    new Span("a/spec.md", 1, 2))
                .node(
                    new CanonicalId("a#requirement:pay"),
                    NodeKind.REQUIREMENT,
                    new Span("a/spec.md", 3, 4))
                .node(
                    new CanonicalId("a#scenario:paid"),
                    NodeKind.SCENARIO,
                    new Span("a/spec.md", 4, 4))
                .mention("a#requirement:hold", 2, "a#requirement:pay")
                .mention("a#requirement:hold", 2, "a#scenario:paid")
                .mention("a#requirement:pay", 3, "a#scenario:paid")
                .mention("a#scenario:paid", 4, "a#requirement:pay")
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of("a/spec.md", "hold\nsees pay\npay\npaid\n"));
    FakeModel model = new FakeModel("none");

    new ModelCheck(
            model,
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()))
        .run(linked, List.of());

    assertThat(model.asked()).isEmpty();
  }

  @Test
  void advisoryCheckNoticesThatItsFindingsLeaveTheExitCodeAlone() {
    ModelCheck check =
        new ModelCheck(
            new FakeModel("none"),
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()));

    assertThat(check.run(tree, List.of()).notices())
        .containsExactly("the check `meaning` is advisory: its findings leave the exit code alone");
  }

  @Test
  void reportingCheckMarksEachFindingAdvisory() {
    ModelCheck check =
        new ModelCheck(
            new FakeModel("Duplicate: both keep open orders"),
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()));

    assertThat(check.run(tree, List.of()).findings())
        .containsExactly(
            new Finding(
                "meaning",
                "cart/spec.md",
                1,
                "requirements `cart#requirement:hold` and `cart#requirement:pay` state the same"
                    + " rule: both keep open orders",
                true));
  }

  @Test
  void seededMutantsTheModelCallsContradictionsGiveRecall() {
    FakeModel model =
        new FakeModel("contradiction: a", "none", "contradiction: b", "contradiction: c", "none");

    ModelCheck.Recall recall =
        new ModelCheck(
                model,
                Duration.ofMinutes(10),
                new ModelCheck.Calibration("m", new Meaning(0.9), Gating.none(), List.of()))
            .recall(tree);

    assertThat(recall).isEqualTo(new ModelCheck.Recall(3, 5));
    assertThat(model.asked())
        .extracting(asked -> asked.substring(asked.indexOf("\n\n") + 2))
        .containsExactly(
            """
            Second requirement, `cart#requirement:hold`:
            ### Requirement: Hold
            The cart SHALL NOT hold 3 `open` orders.\
            """,
            """
            Second requirement, `cart#requirement:hold`:
            ### Requirement: Hold
            The cart SHALL hold 4 `open` orders.\
            """,
            """
            Second requirement, `cart#requirement:pay`:
            ### Requirement: Pay
            Payment SHALL NOT move `open` orders to `paid`.\
            """,
            """
            Second requirement, `cart#requirement:pay`:
            ### Requirement: Pay
            Payment SHALL move `paid` orders to `open`.\
            """,
            """
            Second requirement, `cart#requirement:ship`:
            ### Requirement: Ship
            Shipping SHALL NOT take orders.\
            """);
  }
}
