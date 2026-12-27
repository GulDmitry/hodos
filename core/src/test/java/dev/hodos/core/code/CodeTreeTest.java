package dev.hodos.core.code;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FakeSpecTree;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class CodeTreeTest {

  @Test
  void treeWithSourceRootHoldsTheCodeSymbolKindBesideThoseOfItsSpecs() {
    CodeTree tree =
        new CodeTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of()),
            new CodeFacts(
                new FakeSymbols(Set.of(), Map.of(), Set.of(), true),
                new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
                List::of));

    assertThat(tree.kinds()).containsExactlyInAnyOrder(NodeKind.REQUIREMENT, NodeKind.CODE_SYMBOL);
  }
}
