package dev.hodos.core.code;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.MemoryDeclarations;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FakeSpecTree;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Passage;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

  @Test
  void whenCodeFactsAreOffThenTheTreePagesAsItsWrappedTreeDoes() {
    Node requirement = TestRequirementBuilder.requirement("links");
    CodeTree tree =
        new CodeTree(
            new FakeSpecTree(
                new Graph(List.of(requirement), List.of(), List.of()),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of()),
            new CodeFacts(
                new FakeSymbols(Set.of(), Map.of(), Set.of(), false),
                new SourceCode(List.of(), new TreeMap<>(), new TreeMap<>()),
                List::of));

    SpecPage page = tree.page("specs/shop.md", MemoryDeclarations.of(List.of()));

    assertThat(tree.paths()).containsExactly("specs/shop.md");
    assertThat(page.nodes()).containsExactly(requirement);
  }

  @Test
  void whenCodeFactsAreOnThenTheSymbolPageIsReadWholeAndTheSpecPageKeepsItsOwnNodes() {
    Node requirement = TestRequirementBuilder.requirement("links");
    DocumentTree spec =
        new DocumentTree(
            "specs/shop.md",
            Optional.empty(),
            List.of(
                new Passage(
                    List.of(new Code("Cart", new Span("specs/shop.md", 4, 4))),
                    new Span("specs/shop.md", 4, 4))));
    CodeTree tree =
        new CodeTree(
            new FakeSpecTree(
                new Graph(List.of(requirement), List.of(), List.of()),
                Set.of(NodeKind.REQUIREMENT),
                Map.of("specs/shop.md", spec),
                Map.of()),
            new CodeFacts(
                new FakeSymbols(
                    Set.of("Cart"), Map.of("Cart", new Span("src/Cart.src", 2, 8)), Set.of(), true),
                new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
                List::of));
    MemoryDeclarations declarations = MemoryDeclarations.of(List.of());

    SpecPage symbolPage = tree.page("src/Cart.src", declarations);

    assertThat(tree.paths()).containsExactly("specs/shop.md", "src/Cart.src");
    assertThat(symbolPage.nodes())
        .extracting(Node::id)
        .containsExactly(CanonicalId.namespaced("", "code", "Cart"));
    assertThat(tree.page("specs/shop.md", declarations).nodes()).contains(requirement);
    assertThat(tree.declared("src/Cart.src").ids()).isEmpty();
  }
}
