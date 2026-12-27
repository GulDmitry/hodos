package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;

final class TestLedgerBuilder {

  TestGraphBuilder ledgerIn(String first, String second) {
    return new TestGraphBuilder()
        .node(
            new CanonicalId(first + "#term:ledger"),
            NodeKind.TERM,
            new Span(first, 5, 5),
            Map.of("definition", "The book of all postings."))
        .node(
            new CanonicalId(second + "#term:ledger"),
            NodeKind.TERM,
            new Span(second, 8, 8),
            Map.of("definition", "The list of parcels."));
  }
}
