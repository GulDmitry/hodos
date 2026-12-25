package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.change.Stamps;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.model.Stamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StampsGateTest {

  private final CanonicalId charge = new CanonicalId("pay#requirement:charge");
  private final Span span = new Span("specs/pay/spec.md", 1, 2);
  private final FakeSpecTree tree =
      new FakeSpecTree(
          new TestGraphBuilder()
              .node(charge, NodeKind.REQUIREMENT, span)
              .edge(
                  new Edge(
                      charge,
                      EdgeKind.MENTIONS,
                      new CanonicalId("#code:Ledger"),
                      new Span("specs/pay/spec.md", 2, 2),
                      "Ledger",
                      "Ledger"))
              .build(),
          Set.of(),
          Set.of(NodeKind.REQUIREMENT),
          Map.of(),
          Map.of(span.file(), "### Requirement: Charge\nThe system SHALL charge by `Ledger`.\n"));

  @Test
  void aLinkWhoseRequirementChangedSinceItsStampIsSuspect() {
    StampsGate gate =
        new StampsGate(
            new FakeStampStore(
                Optional.of(
                    List.of(
                        new Stamp(
                            "pay#requirement:charge", "mentions", "#code:Ledger", "earlier")))));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "stamps",
                "specs/pay/spec.md",
                2,
                "link `pay#requirement:charge` mentions `#code:Ledger` is suspect: its"
                    + " specification end changed since it was stamped; review it and run `hodos"
                    + " check --stamp`"));
  }

  @Test
  void aStampWhoseLinkIsGoneIsStale() {
    StampsGate gate =
        new StampsGate(
            new FakeStampStore(
                Optional.of(
                    List.of(new Stamp("pay#requirement:charge", "mentions", "#code:Gone", "x")))));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "stamps",
                "hodos-stamps.json",
                1,
                "the stamp of link `pay#requirement:charge` mentions `#code:Gone` is stale: the"
                    + " link is gone; run `hodos check --stamp`"));
  }

  @Test
  void aLinkStampedOnTheTreeAsItStandsIsNotReported() {
    StampsGate gate =
        new StampsGate(
            new FakeStampStore(Optional.of(List.copyOf(new Stamps().of(tree).keySet()))));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aLinkNeverStampedIsNotReported() {
    assertThat(new StampsGate(new FakeStampStore(Optional.of(List.of()))).run(tree).findings())
        .isEmpty();
  }

  @Test
  void noStampsFileGivesOneNotice() {
    assertThat(new StampsGate(new FakeStampStore(Optional.empty())).run(tree))
        .isEqualTo(
            new GateResult(
                List.of(),
                List.of("no hodos-stamps.json, so no reviewed link was judged suspect")));
  }

  @Test
  void theGateIsNamedStamps() {
    assertThat(new StampsGate(new FakeStampStore(Optional.empty())).id()).isEqualTo("stamps");
  }
}
