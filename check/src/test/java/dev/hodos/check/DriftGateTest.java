package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.change.Revision;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DriftGateTest {

  private final CanonicalId charge = new CanonicalId("pay#requirement:charge");
  private final Span span = new Span("specs/pay/spec.md", 1, 2);
  private final Edge namesLedger =
      new Edge(
          charge, EdgeKind.MENTIONS, new CanonicalId("#code:Ledger"), span, "Ledger", "Ledger");

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "a reworded requirement whose named code stood still is one finding | charges | charge"
            + " | post() | post() | requirement `pay#requirement:charge` was reworded while the"
            + " code it names stood still: `Ledger`",
        "changed code under a requirement whose text stood still is one finding | charge | charge"
            + " | post() | post(cents) | the code requirement `pay#requirement:charge` names"
            + " changed while its text stood still: `Ledger`",
        "a requirement and its code changed together are not reported | charge | charges"
            + " | post() | post(cents) |",
        "a requirement and its code standing still are not reported | charge | charge | post()"
            + " | post() |"
      })
  void aRequirementIsDriftWhenItsTextOrItsNamedCodeMovedWithoutTheOther(
      String situation, String was, String is, String codeWas, String codeIs, String message) {
    Revision earlier =
        new Revision(
            new FakeSpecTree(
                new TestGraphBuilder()
                    .node(charge, NodeKind.REQUIREMENT, span)
                    .edge(namesLedger)
                    .build(),
                Set.of(),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of(span.file(), "### Requirement: Charge\nThe system SHALL " + was + ".\n")),
            new FakeSymbols(Map.of("Ledger", codeWas)));
    FakeSpecTree later =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(charge, NodeKind.REQUIREMENT, span)
                .edge(namesLedger)
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(span.file(), "### Requirement: Charge\nThe system SHALL " + is + ".\n"));

    GateResult result =
        new DriftGate(Optional.of(earlier), new FakeSymbols(Map.of("Ledger", codeIs)), false)
            .run(later);

    assertThat(result.findings())
        .as(situation)
        .isEqualTo(
            message == null
                ? List.of()
                : List.of(new Finding("drift", span.file(), 1, message, true)));
  }

  @ParameterizedTest
  @CsvSource({
    "REQUIREMENT, pay#requirement:charge, #code:Ledger, false",
    "REQUIREMENT, pay#requirement:refund, #code:Ledger, true",
    "REQUIREMENT, pay#requirement:charge, #term:ledger, true",
    "SECTION, pay#requirement:charge, #code:Ledger, true"
  })
  void aRewordedRequirementNamingNoResolvedCodeOfItsOwnOrASectionIsNotReported(
      NodeKind kind, String from, String to, boolean resolved) {
    Edge mention =
        new Edge(
            new CanonicalId(from),
            EdgeKind.MENTIONS,
            new CanonicalId(to),
            span,
            "Ledger",
            "Ledger",
            resolved,
            new TreeMap<>());
    Revision earlier =
        new Revision(
            new FakeSpecTree(
                new TestGraphBuilder().node(charge, kind, span).edge(mention).build(),
                Set.of(),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of(span.file(), "### Requirement: Charge\nThe system SHALL charge.\n")),
            new FakeSymbols(Map.of()));
    FakeSpecTree later =
        new FakeSpecTree(
            new TestGraphBuilder().node(charge, kind, span).edge(mention).build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(span.file(), "### Requirement: Charge\nThe system SHALL bill.\n"));

    assertThat(
            new DriftGate(Optional.of(earlier), new FakeSymbols(Map.of()), false)
                .run(later)
                .findings())
        .isEmpty();
  }

  @Test
  void anAddedRequirementIsNotDrift() {
    Revision earlier =
        new Revision(
            new FakeSpecTree(new TestGraphBuilder().build(), Set.of()),
            new FakeSymbols(Map.of("Ledger", "post()")));
    FakeSpecTree later =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(charge, NodeKind.REQUIREMENT, span)
                .edge(namesLedger)
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(span.file(), "### Requirement: Charge\nThe system SHALL charge.\n"));

    assertThat(
            new DriftGate(Optional.of(earlier), new FakeSymbols(Map.of("Ledger", "post(c)")), false)
                .run(later)
                .findings())
        .isEmpty();
  }

  @Test
  void noEarlierRevisionGivesOneNotice() {
    GateResult result =
        new DriftGate(Optional.empty(), new FakeSymbols(Map.of()), false)
            .run(new FakeSpecTree(new TestGraphBuilder().build(), Set.of()));

    assertThat(result)
        .isEqualTo(
            new GateResult(
                List.of(),
                List.of("no earlier revision was given with `--since`, so drift was not read")));
  }

  @Test
  void driftSetGatingFailsTheRun() {
    Revision earlier =
        new Revision(
            new FakeSpecTree(
                new TestGraphBuilder()
                    .node(charge, NodeKind.REQUIREMENT, span)
                    .edge(namesLedger)
                    .build(),
                Set.of(),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of(span.file(), "### Requirement: Charge\nThe system SHALL charge.\n")),
            new FakeSymbols(Map.of("Ledger", "post()")));
    FakeSpecTree later =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(charge, NodeKind.REQUIREMENT, span)
                .edge(namesLedger)
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(span.file(), "### Requirement: Charge\nThe system SHALL bill.\n"));

    assertThat(
            new DriftGate(Optional.of(earlier), new FakeSymbols(Map.of("Ledger", "post()")), true)
                .run(later)
                .findings())
        .extracting(Finding::advisory)
        .containsExactly(false);
  }

  @Test
  void theGateIsNamedDrift() {
    assertThat(new DriftGate(Optional.empty(), new FakeSymbols(Map.of()), false).id())
        .isEqualTo("drift");
  }
}
