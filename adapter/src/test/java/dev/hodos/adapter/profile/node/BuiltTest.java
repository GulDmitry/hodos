package dev.hodos.adapter.profile.node;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.profile.IdRule;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Selection;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Table;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BuiltTest {

  private final Built built =
      new Built(
          new NodeRule(
              NodeKind.DECISION,
              "part",
              new Selection("field-table", List.of(), Optional.of("Decisions")),
              Optional.empty(),
              new IdRule(List.of(), Optional.empty(), Optional.empty()),
              Optional.empty(),
              List.of()),
          new Node(
              CanonicalId.namespaced("", "decision", "D1"),
              NodeKind.DECISION,
              "part",
              new Span("a.md", 10, 20)));

  @Test
  void tableOfTheNodesOwnFileIsClaimedAfterAnEarlierTableOfAnotherFile() {
    Table own = TestTableBuilder.table("a.md", 15, 17);
    List<Block> blocks = List.of(TestTableBuilder.table("b.md", 12, 14), own);

    assertThat(built.claims(own, blocks)).isTrue();
  }

  @Test
  void tableStartingOnTheLineTheNodeStartsIsNotClaimed() {
    Table above = TestTableBuilder.table("a.md", 10, 12);

    assertThat(built.claims(above, List.of(above))).isFalse();
  }

  @Test
  void tableEndingPastTheNodesLastLineIsNotClaimed() {
    Table past = TestTableBuilder.table("a.md", 15, 21);

    assertThat(built.claims(past, List.of(past))).isFalse();
  }
}
