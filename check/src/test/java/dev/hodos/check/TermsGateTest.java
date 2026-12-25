package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class TermsGateTest {

  private final TermsGate gate = new TermsGate();

  @Test
  void markedTermNoTermNodeCarriesNamesRequirementAndTermBesideTheDiagnosticOfAnotherCode() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .diagnostic("broken-link", "settlement", new Span("pay/spec.md", 7, 7))
                .node(
                    new CanonicalId("glossary.md#term:ledger"),
                    NodeKind.TERM,
                    new Span("glossary.md", 3, 3),
                    Map.of("aliases", "book"))
                .node(
                    new CanonicalId("pay/spec.md#settlement"),
                    NodeKind.SECTION,
                    new Span("pay/spec.md", 6, 9))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle"),
                        EdgeKind.LINKS,
                        new CanonicalId("pay#term:fee"),
                        new Span("pay/spec.md", 8, 8),
                        "fee",
                        "fee",
                        false,
                        new TreeMap<>()))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("pay#decision:D9"),
                        new Span("pay/spec.md", 9, 9),
                        "D9",
                        "D9",
                        false,
                        new TreeMap<>()))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("pay#term:settlement"),
                        new Span("pay/spec.md", 7, 7),
                        "settlement",
                        "{settlement}",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "terms",
                "pay/spec.md",
                7,
                "term `settlement` of `pay#requirement:settle` is defined by no term node"));
  }

  @Test
  void markedAliasOfDefinedTermGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("glossary.md#term:ledger"),
                    NodeKind.TERM,
                    new Span("glossary.md", 3, 3),
                    Map.of("aliases", "book, journal"))
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("glossary.md#term:ledger"),
                        new Span("pay/spec.md", 7, 7),
                        "journal",
                        "{journal}"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree)).isEqualTo(GateResult.of(List.of()));
  }

  @Test
  void profileWithoutGlossaryGivesNothingAndSaysSoOnce() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .edge(
                    new Edge(
                        new CanonicalId("pay#requirement:settle"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("pay#term:settlement"),
                        new Span("pay/spec.md", 7, 7),
                        "settlement",
                        "{settlement}",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of());

    GateResult result = gate.run(tree);

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly("the profile gives no glossary, so no term was checked");
  }

  @Test
  void termUsedOutsideItsReachNamesRequirementTermAndItsDefinitionBesideAnAmbiguousOne() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("shipping#term:parcel"),
                    NodeKind.TERM,
                    new Span("shipping/glossary.md", 3, 3))
                .node(
                    new CanonicalId("billing#term:fee"),
                    NodeKind.TERM,
                    new Span("billing/glossary.md", 3, 3))
                .node(
                    new CanonicalId("shipping#term:fee"),
                    NodeKind.TERM,
                    new Span("shipping/glossary.md", 4, 4))
                .edge(
                    new Edge(
                        new CanonicalId("billing#requirement:pay"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("billing#term:Parcel"),
                        new Span("billing/spec.md", 7, 7),
                        "Parcel",
                        "{Parcel}",
                        false,
                        new TreeMap<>()))
                .edge(
                    new Edge(
                        new CanonicalId("billing#requirement:pay"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("billing#term:fee"),
                        new Span("billing/spec.md", 7, 7),
                        "fee",
                        "{fee}",
                        false,
                        new TreeMap<>()))
                .diagnostic(
                    "ambiguous-reference",
                    "fee",
                    new Span("billing/spec.md", 7, 7),
                    new Span("billing/glossary.md", 3, 3),
                    new Span("shipping/glossary.md", 4, 4))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "terms",
                "billing/spec.md",
                7,
                "term `Parcel` of `billing#requirement:pay` is defined outside its reach,"
                    + " in shipping/glossary.md"));
  }

  @Test
  void wordNamingOneTermAndAliasingAnotherGivesOneFindingNamingBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("glossary.md#term:order"),
                    NodeKind.TERM,
                    new Span("glossary.md", 3, 3))
                .node(
                    new CanonicalId("glossary.md#term:purchase"),
                    NodeKind.TERM,
                    new Span("glossary.md", 4, 4),
                    Map.of("aliases", "buy, , order"))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "terms", "glossary.md", 3, "word `order` names 2 terms: `order`, `purchase`"));
  }

  @Test
  void twoTermsDifferingOnlyInTheCaseOfTheirFirstLetterGiveOneFindingNamingBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("glossary.md#term:Order"),
                    NodeKind.TERM,
                    new Span("glossary.md", 3, 3))
                .node(
                    new CanonicalId("glossary.md#term:order"),
                    NodeKind.TERM,
                    new Span("glossary.md", 4, 4))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding("terms", "glossary.md", 3, "word `order` names 2 terms: `Order`, `order`"));
  }

  @Test
  void termDefinedInTwoFilesWithOtherTextNamesBothDefinitions() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("billing/glossary.md#term:ledger"),
                    NodeKind.TERM,
                    new Span("billing/glossary.md", 5, 5),
                    Map.of("definition", "The book of all postings."))
                .node(
                    new CanonicalId("shipping/glossary.md#term:ledger"),
                    NodeKind.TERM,
                    new Span("shipping/glossary.md", 8, 8),
                    Map.of("definition", "The list of parcels."))
                .node(
                    new CanonicalId("zone/glossary.md#term:ledger"),
                    NodeKind.TERM,
                    new Span("zone/glossary.md", 1, 1),
                    Map.of("definition", "  "))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "terms",
                "billing/glossary.md",
                5,
                "term `ledger` is defined 2 times with other text: billing/glossary.md:5,"
                    + " shipping/glossary.md:8"));
  }

  @Test
  void termDefinedTwiceWithEqualTextGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("billing/glossary.md#term:ledger"),
                    NodeKind.TERM,
                    new Span("billing/glossary.md", 5, 5),
                    Map.of("definition", "The book of all postings."))
                .node(
                    new CanonicalId("shipping/glossary.md#term:ledger"),
                    NodeKind.TERM,
                    new Span("shipping/glossary.md", 8, 8),
                    Map.of("aliases", "book", "definition", "The book of all postings. "))
                .node("shipping/glossary.md", NodeKind.DOCUMENT)
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedTerms() {
    assertThat(gate.id()).isEqualTo("terms");
  }

  @Test
  void oneWordDefinedInTwoContextsIsNoFinding() {
    assertThat(
            gate.run(ledgerIn("business/billing/glossary.md", "business/shipping/glossary.md"))
                .findings())
        .isEmpty();
  }

  @Test
  void oneWordDefinedTwiceInOneContextIsOneFinding() {
    assertThat(
            gate.run(ledgerIn("business/billing/glossary.md", "business/billing/more.md"))
                .findings())
        .hasSize(1);
  }

  private static FakeSpecTree ledgerIn(String first, String second) {
    return new FakeSpecTree(
        new TestGraphBuilder()
            .node(
                new CanonicalId(first + "#term:ledger"),
                NodeKind.TERM,
                new Span(first, 5, 5),
                Map.of("definition", "The book of all postings."))
            .node(
                new CanonicalId(second + "#term:ledger"),
                NodeKind.TERM,
                new Span(second, 8, 8),
                Map.of("definition", "The list of parcels."))
            .build(),
        Set.of(),
        Set.of(NodeKind.DOCUMENT, NodeKind.TERM),
        Map.of(),
        Map.of());
  }
}
