package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScopeGraphTest {

  @Test
  void declarationOfPrivateFileScopeIsNotVisibleFromItsParent() {
    Node test =
        new Node(
            CanonicalId.namespaced("billing/deltas/refund.md", "local", "T3"),
            NodeKind.TEST,
            "spec",
            new Span("billing/deltas/refund.md", 5, 5));
    ScopeGraph graph =
        new ScopeGraph(
            List.of(
                new Scope("", Optional.empty(), true, ""),
                new Scope("billing", Optional.of(""), true, "billing"),
                new Scope("billing/deltas/refund.md", Optional.of("billing"), false, "refund.md")),
            List.of(new Declaration(test, "local", "billing")));

    assertThat(graph.visible("billing", "local", "T3")).isEmpty();
    assertThat(graph.visible("billing/deltas/refund.md", "local", "T3"))
        .containsExactly(new Declaration(test, "local", "billing"));
  }

  @Test
  void aliasOfTermIsVisibleAndNamesTheTermsNode() {
    Node ledger =
        new Node(
            CanonicalId.namespaced("", "term", "ledger"),
            NodeKind.TERM,
            "spec",
            new Span("glossary.md", 3, 3));
    ScopeGraph graph =
        new ScopeGraph(
            List.of(new Scope("", Optional.empty(), true, "")),
            List.of(
                new Declaration(ledger, "term", ""),
                new Declaration(ledger, "term", "", Optional.of("journal"))));

    assertThat(graph.visible("", "term", "journal"))
        .containsExactly(new Declaration(ledger, "term", "", Optional.of("journal")));
  }

  @ParameterizedTest
  @CsvSource({
    "Settlement, settlement, 1",
    "settlement, Settlement, 1",
    "Api, API, 0",
    "SETTLEMENT, settlement, 0"
  })
  void termMatchesWhateverTheCaseOfItsFirstLetterAndOnlyThat(
      String written, String defined, int bound) {
    Node term =
        new Node(
            CanonicalId.namespaced("", "term", defined),
            NodeKind.TERM,
            "spec",
            new Span("glossary.md", 3, 3));
    ScopeGraph graph =
        new ScopeGraph(
            List.of(new Scope("", Optional.empty(), true, "")),
            List.of(new Declaration(term, "term", "")));

    assertThat(graph.visible("", "term", written)).hasSize(bound);
  }

  @Test
  void idOfAnotherNamespaceMatchesOnlyAsWritten() {
    Node decision =
        new Node(
            CanonicalId.namespaced("", "decision", "D7"),
            NodeKind.DECISION,
            "spec",
            new Span("decisions.md", 3, 3));
    ScopeGraph graph =
        new ScopeGraph(
            List.of(new Scope("", Optional.empty(), true, "")),
            List.of(new Declaration(decision, "decision", "")));

    assertThat(graph.visible("", "decision", "d7")).isEmpty();
  }
}
