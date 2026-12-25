package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OutcomesGateTest {

  private final OutcomesGate gate = new OutcomesGate();

  @Test
  void samePreconditionAndTriggerSettingOneEntityToTwoStatesGiveOneFindingNamingBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "open", "initial", 3)
                .state("order", "paid", "", 4)
                .state("order", "closed", "terminal", 5)
                .state("invoice", "sent", "initial, terminal", 6)
                .graph()
                .node(
                    new CanonicalId("pay#requirement:settle/by-card"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 7, 10),
                    Map.of(
                        "given", "the order is `open`",
                        "when", "the buyer posts the journal",
                        "then", "the order becomes `paid`\nthe receipt is sent"))
                .node(
                    new CanonicalId("billing#requirement:close/by-card"),
                    NodeKind.SCENARIO,
                    new Span("refund/spec.md", 12, 15),
                    Map.of(
                        "given", "The order is `open`.",
                        "when", "the buyer posts the ledger",
                        "then",
                            "the order becomes `closed`\nthe order stays `closed`"
                                + "\nthe invoice is `sent` with its receipt"))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle/by-card"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#term:ledger"),
                        new Span("pay/spec.md", 9, 9),
                        "journal",
                        "journal"))
                .edge(
                    new Edge(
                        new CanonicalId("billing#requirement:close/by-card"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#term:ledger"),
                        new Span("refund/spec.md", 14, 14),
                        "ledger",
                        "ledger"))
                .edge(
                    new Edge(
                        new CanonicalId("billing#requirement:close/by-card"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#term:receipt"),
                        new Span("refund/spec.md", 15, 15),
                        "receipt",
                        "receipt",
                        false,
                        Collections.emptySortedMap()))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle/by-card"),
                        EdgeKind.LINKS,
                        new CanonicalId("buyers.md"),
                        new Span("pay/spec.md", 9, 9),
                        "buyers.md",
                        "buyer",
                        false,
                        Collections.emptySortedMap()))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            GateResult.of(
                List.of(
                    new Finding(
                        "outcomes",
                        "refund/spec.md",
                        12,
                        "scenario `billing#requirement:close/by-card` sets `order` to `closed`,"
                            + " `pay#requirement:settle/by-card` in the same situation to"
                            + " `paid`"))));
  }

  @Test
  void differingTriggersReportNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "paid", "", 4)
                .state("order", "closed", "terminal", 5)
                .graph()
                .node(
                    new CanonicalId("pay#requirement:settle/by-card"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 7, 10),
                    Map.of("when", "the buyer pays", "then", "the order becomes `paid`"))
                .node(
                    new CanonicalId("pay#requirement:settle/a-cancel"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 12, 15),
                    Map.of("when", "the buyer cancels", "then", "the order becomes `closed`"))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree)).isEqualTo(GateResult.of(List.of()));
  }

  @Test
  void thenNegatingAStateSetsNoStateAndReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "paid", "", 4)
                .state("order", "closed", "terminal", 5)
                .graph()
                .node(
                    new CanonicalId("pay#requirement:settle/by-card"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 7, 10),
                    Map.of("when", "the buyer pays", "then", "the order becomes `paid`"))
                .node(
                    new CanonicalId("pay#requirement:settle/twice"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 12, 15),
                    Map.of("when", "the buyer pays", "then", "the order is not `closed`"))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree)).isEqualTo(GateResult.of(List.of()));
  }

  @Test
  void oneWordResolvingToTwoNodesIsTwoTriggers() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "paid", "", 4)
                .state("order", "closed", "terminal", 5)
                .graph()
                .node(
                    new CanonicalId("pay#requirement:settle/a-post"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 7, 10),
                    Map.of("when", "the buyer posts the ledger", "then", "the order is `paid`"))
                .node(
                    new CanonicalId("refund#requirement:close/a-post"),
                    NodeKind.SCENARIO,
                    new Span("refund/spec.md", 7, 10),
                    Map.of("when", "the buyer posts the ledger", "then", "the order is `closed`"))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle/a-post"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("pay#term:ledger"),
                        new Span("pay/spec.md", 8, 8),
                        "ledger",
                        "ledger"))
                .edge(
                    new Edge(
                        new CanonicalId("refund#requirement:close/a-post"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("refund#term:ledger"),
                        new Span("refund/spec.md", 8, 8),
                        "ledger",
                        "ledger"))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree)).isEqualTo(GateResult.of(List.of()));
  }

  @Test
  void clauseHoldingAnUnresolvedTermLeavesThePairUncompared() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestMachineBuilder()
                .state("order", "paid", "", 4)
                .state("order", "closed", "terminal", 5)
                .graph()
                .node(
                    new CanonicalId("pay#requirement:settle/by-card"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 7, 10),
                    Map.of("when", "the buyer sends the parcel", "then", "the order is `paid`"))
                .node(
                    new CanonicalId("pay#requirement:settle/a-parcel"),
                    NodeKind.SCENARIO,
                    new Span("pay/spec.md", 12, 15),
                    Map.of("when", "the buyer sends the parcel", "then", "the order is `closed`"))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle/a-parcel"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("pay#term:parcel"),
                        new Span("pay/spec.md", 13, 13),
                        "parcel",
                        "parcel",
                        false,
                        Collections.emptySortedMap()))
                .build(),
            Set.of(),
            Set.of(NodeKind.STATE, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree)).isEqualTo(GateResult.of(List.of()));
  }

  @Test
  void profileGivingNoStateNodeGivesOneNoticeAndNoFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().build(),
            Set.of(),
            Set.of(NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(), List.of("the profile gives no states, so no outcome was checked")));
  }

  @Test
  void theGateIsNamedOutcomes() {
    assertThat(gate.id()).isEqualTo("outcomes");
  }
}
