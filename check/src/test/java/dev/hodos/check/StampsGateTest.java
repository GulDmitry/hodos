package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.change.Stamps;
import dev.hodos.core.config.Exemption;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.finding.Stamp;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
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
                            "pay#requirement:charge", "mentions", "#code:Ledger", "earlier")))),
            new Exemptions(List.of()));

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
                    List.of(new Stamp("pay#requirement:charge", "mentions", "#code:Gone", "x")))),
            new Exemptions(List.of()));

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
            new FakeStampStore(Optional.of(List.copyOf(new Stamps(_ -> false).of(tree).keySet()))),
            new Exemptions(List.of()));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aLinkNeverStampedIsNotReported() {
    assertThat(
            new StampsGate(new FakeStampStore(Optional.of(List.of())), new Exemptions(List.of()))
                .run(tree)
                .findings())
        .isEmpty();
  }

  @Test
  void noStampsFileGivesOneNotice() {
    assertThat(
            new StampsGate(new FakeStampStore(Optional.empty()), new Exemptions(List.of()))
                .run(tree))
        .isEqualTo(
            new GateResult(
                List.of(),
                List.of("no hodos-stamps.json, so no reviewed link was judged suspect")));
  }

  @Test
  void aRequirementToOperationLinkIsSuspectWhenItsRequirementIsReworded() {
    CanonicalId operation = new CanonicalId("api.yaml#operation:charge");
    Span operationSpan = new Span("api.yaml", 1, 1);
    Edge specifies =
        new Edge(
            charge, EdgeKind.SPECIFIES, operation, new Span("specs/pay/spec.md", 2, 2), "x", "x");
    var graph =
        new TestGraphBuilder()
            .node(charge, NodeKind.REQUIREMENT, span)
            .node(operation, NodeKind.OPERATION, operationSpan)
            .edge(specifies)
            .build();
    FakeSpecTree stamped =
        new FakeSpecTree(
            graph,
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(span.file(), "### Requirement: Charge\nThe system SHALL charge.\n"));
    FakeSpecTree reworded =
        new FakeSpecTree(
            graph,
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(span.file(), "### Requirement: Charge\nThe system SHALL charge twice.\n"));
    StampsGate gate =
        new StampsGate(
            new FakeStampStore(
                Optional.of(List.copyOf(new Stamps(_ -> false).of(stamped).keySet()))),
            new Exemptions(List.of()));

    assertThat(gate.run(reworded).findings())
        .extracting(Finding::message)
        .containsExactly(
            "link `pay#requirement:charge` specifies `api.yaml#operation:charge` is suspect: its"
                + " specification end changed since it was stamped; review it and run `hodos check"
                + " --stamp`");
  }

  @Test
  void aLinkWhoseSourceFileIsExemptFromStampsGivesNoStamp() {
    String archived = "dialect/changes/archive/a/specs/pay/spec.md";
    Edge delta =
        new Edge(
            new CanonicalId("dialect/changes/archive/a#change:a"),
            EdgeKind.SPECIFIES,
            charge,
            new Span(archived, 3, 3),
            "x",
            "x");
    FakeSpecTree archivedTree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(charge, NodeKind.REQUIREMENT, span)
                .node(delta.from(), NodeKind.CHANGE, new Span(archived, 1, 1))
                .edge(delta)
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(span.file(), "### Requirement: Charge\nThe system SHALL charge.\n"));
    Exemptions exempt =
        new Exemptions(
            List.of(new Exemption("dialect/changes/archive/**", List.of("stamps"), "history")));
    assertThat(new Stamps(path -> exempt.exempt("stamps", path)).of(archivedTree)).isEmpty();
    assertThat(new Stamps(_ -> false).of(archivedTree)).hasSize(1);
  }

  @Test
  void theGateIsNamedStamps() {
    assertThat(new StampsGate(new FakeStampStore(Optional.empty()), new Exemptions(List.of())).id())
        .isEqualTo("stamps");
  }
}
