package dev.hodos.core.code;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceMentions.SourceMention;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class CodeFactsRealizesTest {

  @Test
  void anIdTheCommentNamesIsTheRealizesEdgeFromItsTypeToItsRequirement() {
    Node requirement =
        new Node(
            CanonicalId.namespaced("specs/shop.md", "requirement", "ABC-42"),
            NodeKind.REQUIREMENT,
            "spec",
            new Span("specs/shop.md", 3, 9));
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(
                Set.of(), Map.of("Cart", new Span("src/Cart.src", 4, 20)), Set.of(), true),
            new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
            () -> List.of(new SourceMention("ABC-42", "", new Span("src/Cart.src", 3, 3), "Cart")));

    Graph coded =
        facts.coded(new Graph(List.of(requirement), List.of(), List.of()), _ -> Optional.empty());

    assertThat(coded.nodes())
        .contains(
            new Node(
                CanonicalId.namespaced("", "code", "Cart"),
                NodeKind.CODE_SYMBOL,
                "code",
                new Span("src/Cart.src", 4, 20)));
    assertThat(coded.edges())
        .containsExactly(
            new Edge(
                CanonicalId.namespaced("", "code", "Cart"),
                EdgeKind.REALIZES,
                requirement.id(),
                new Span("src/Cart.src", 3, 3),
                "ABC-42",
                "ABC-42"));
  }

  @Test
  void anIdNoSpecDefinesIsAnUnresolvedEdge() {
    CodeFacts facts =
        TestRequirementBuilder.mentioning("ABC-99", "", new Span("src/Cart.src", 7, 7));

    Graph coded = TestRequirementBuilder.coded(facts);

    assertThat(coded.edges())
        .containsExactly(
            new Edge(
                CanonicalId.namespaced("", "code", "Cart"),
                EdgeKind.REALIZES,
                CanonicalId.namespaced("", "id", "ABC-99"),
                new Span("src/Cart.src", 7, 7),
                "ABC-99",
                "ABC-99",
                false,
                new TreeMap<>()));
  }

  @Test
  void anIdOnlyOneOfTwoRequirementsDeclaresIsRealizedAndResolved() {
    Node wanted = TestRequirementBuilder.requirement("ABC-42");
    CodeFacts facts =
        TestRequirementBuilder.mentioning("ABC-42", "", new Span("src/Cart.src", 3, 3));

    Graph coded =
        TestRequirementBuilder.coded(facts, wanted, TestRequirementBuilder.requirement("ABC-43"));

    assertThat(coded.edges())
        .singleElement()
        .satisfies(edge -> {
          assertThat(edge.to()).isEqualTo(wanted.id());
          assertThat(edge.resolved()).isTrue();
        });
  }

  @Test
  void anIdWithItsNamespaceMatchesOnlyTheDeclarationOfThatNamespace() {
    Node wanted = TestRequirementBuilder.requirement("ABC-42");
    CodeFacts facts =
        TestRequirementBuilder.mentioning("ABC-42", "requirement", new Span("src/Cart.src", 3, 3));

    Graph coded =
        TestRequirementBuilder.coded(
            facts,
            wanted,
            new Node(
                CanonicalId.namespaced("specs/other.md", "x:requirement", "ABC-42"),
                NodeKind.REQUIREMENT,
                "spec",
                new Span("specs/other.md", 1, 2)));

    assertThat(coded.edges())
        .singleElement()
        .satisfies(edge -> {
          assertThat(edge.to()).isEqualTo(wanted.id());
          assertThat(edge.resolved()).isTrue();
        });
  }
}
