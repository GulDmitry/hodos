package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Meaning;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.model.Precision;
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
                "m", new Meaning(true, 0.9), List.of(new Precision("m", "1", 0.8, 0.62))));

    assertThatThrownBy(() -> check.run(tree, List.of()))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            "the check `meaning` is set gating, and its stored precision 0.62 for the model `m`"
                + " and prompt 1 is under the floor 0.9");
  }

  @ParameterizedTest
  @CsvSource({"0, true", "1, false"})
  void promptVersionOtherThanTheStoredOneRunsAsAdvisory(String stored, boolean advisory) {
    ModelCheck check =
        new ModelCheck(
            new FakeModel("contradiction: the cart holds what payment moves"),
            Duration.ofMinutes(10),
            new ModelCheck.Calibration(
                "m", new Meaning(true, 0.9), List.of(new Precision("m", stored, 0.8, 0.95))));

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
            new ModelCheck.Calibration("m", new Meaning(false, 0.9), List.of()))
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

  @Test
  void pairDuplicatesGateReportedIsNotSentToTheModel() {
    FakeModel model = new FakeModel();

    new ModelCheck(
            model,
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(false, 0.9), List.of()))
        .run(
            tree,
            List.of(
                new Finding(
                    "duplicates",
                    "cart/spec.md",
                    1,
                    "requirements `cart#requirement:hold`, `cart#requirement:pay` state the same"
                        + " clauses")));

    assertThat(model.asked()).isEmpty();
  }

  @Test
  void reportingCheckMarksEachFindingAdvisory() {
    ModelCheck check =
        new ModelCheck(
            new FakeModel("Duplicate: both keep open orders"),
            Duration.ofMinutes(10),
            new ModelCheck.Calibration("m", new Meaning(false, 0.9), List.of()));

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
                new ModelCheck.Calibration("m", new Meaning(false, 0.9), List.of()))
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
