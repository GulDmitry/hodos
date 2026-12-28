package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StatesGateTest {

  private final StatesGate gate = new StatesGate();

  @Test
  void scenarioNamingFourthStateOfThreeStateEntityIsReportedWithTheState() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "open", "initial", 3)
                .state("order", "paid", "", 4)
                .state("order", "closed", "terminal", 5)
                .state("invoice", "sent", "initial, terminal", 6)
                .transition("order", "open", "paid", 9)
                .transition("order", "paid", "closed", 10)
                .graph()
                .node(
                    new CanonicalId("orders#requirement:close/an-old-order"),
                    NodeKind.SCENARIO,
                    new Span("orders/spec.md", 7, 9),
                    Map.of(
                        "when", "the invoice of the Order is `closed` for a year",
                        "then", "the order becomes `archived` and the invoice stays `sent`"))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.TRANSITION, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            GateResult.of(
                List.of(
                    new Finding(
                        "states",
                        "orders/spec.md",
                        7,
                        "state `archived` of `order` named by"
                            + " `orders#requirement:close/an-old-order` is not declared"))));
  }

  @Test
  void nonTerminalStateWithNoOutboundTransitionIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "open", "initial", 3)
                .state("order", "paid", "", 4)
                .state("order", "shipped", "", 5)
                .state("order", "closed", "Terminal", 6)
                .state("invoice", "sent", "initial, terminal", 7)
                .transition("order", "open", "paid", 9)
                .transition("order", "paid", "closed", 10)
                .transition("order", "paid", "shipped", 11)
                .graph()
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.TRANSITION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "states",
                "states.md",
                5,
                "state `shipped` of `order` is not terminal and has no transition out"));
  }

  @Test
  void stateNoChainOfTransitionsFromTheInitialOneReachesIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "open", "initial", 3)
                .state("order", "paid", "", 4)
                .state("order", "lost", "", 5)
                .state("order", "closed", "terminal", 6)
                .transition("order", "open", "paid", 9)
                .transition("order", "paid", "closed", 10)
                .transition("order", "lost", "closed", 11)
                .transition("invoice", "paid", "lost", 12)
                .graph()
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.TRANSITION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "states",
                "states.md",
                5,
                "state `lost` of `order` is reached by no chain of transitions from an initial"
                    + " state"));
  }

  @Test
  void stateWhoseNameStartsWithItsEntitysNameIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "open", "initial, terminal", 3)
                .graph()
                .node(
                    new CanonicalId("orders#requirement:close/an-old-order"),
                    NodeKind.SCENARIO,
                    new Span("orders/spec.md", 7, 9),
                    Map.of("then", "the order becomes `order_archived`"))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "states",
                "orders/spec.md",
                7,
                "state `order_archived` of `order` named by"
                    + " `orders#requirement:close/an-old-order` is not declared"));
  }

  @Test
  void stateOfKindNonTerminalWithNoTransitionOutIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "open", "initial", 3)
                .state("order", "shipped", "non-terminal", 4)
                .transition("order", "open", "shipped", 9)
                .graph()
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.TRANSITION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "states",
                "states.md",
                4,
                "state `shipped` of `order` is not terminal and has no transition out"));
  }

  @Test
  void entitySpelledInAnotherCaseIsTheSameEntity() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("Order", "open", "initial", 3)
                .state("order", "closed", "terminal", 4)
                .transition("ORDER", "open", "closed", 9)
                .graph()
                .node(
                    new CanonicalId("orders#requirement:close/an-old-order"),
                    NodeKind.SCENARIO,
                    new Span("orders/spec.md", 7, 9),
                    Map.of("then", "the order becomes `closed`"))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.TRANSITION, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void profileGivingNoStateNodeGivesOneNoticeAndNoFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("orders#requirement:close/an-old-order"),
                    NodeKind.SCENARIO,
                    new Span("orders/spec.md", 7, 9),
                    Map.of("when", "the order is `closed`", "then", "the order is `archived`"))
                .build(),
            Set.of(),
            Set.of(NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(), List.of("the profile gives no states, so no state was checked")));
  }

  @Test
  void theGateIsNamedStates() {
    assertThat(gate.id()).isEqualTo("states");
  }

  @Test
  void valueSetReadAsStatesWithNoTransitionGivesOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "open", "", 3)
                .state("order", "paid", "", 4)
                .graph()
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.TRANSITION),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(),
                List.of(
                    "entity `order` has states and no transition, so its states read as a value"
                        + " set and no chain was checked")));
  }
}
