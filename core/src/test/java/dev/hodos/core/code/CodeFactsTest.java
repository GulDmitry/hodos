package dev.hodos.core.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceMentions.SourceMention;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class CodeFactsTest {

  @Test
  void requirementNamingClassGivesMentionOfItsCodeSymbolResolvedOnlyWhenSourceRootDeclaresIt() {
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("check#requirement:links"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("specs/check/spec.md", 3, 6)),
                new Node(
                    new CanonicalId("check#requirement:links/a-link"),
                    NodeKind.SCENARIO,
                    "spec",
                    new Span("specs/check/spec.md", 4, 4))),
            List.of(),
            List.of());
    DocumentTree spec =
        new DocumentTree(
            "specs/check/spec.md",
            Optional.empty(),
            List.of(
                new Passage(
                    List.of(new Code("GateResult", new Span("specs/check/spec.md", 2, 2))),
                    new Span("specs/check/spec.md", 2, 2)),
                new Passage(
                    List.of(new Code("ExampleGate", new Span("specs/check/spec.md", 4, 4))),
                    new Span("specs/check/spec.md", 4, 4)),
                new FencedBlock("java", "OldGate gate;", new Span("specs/check/spec.md", 5, 5)),
                new Passage(
                    List.of(
                        new Text("Run by ", new Span("specs/check/spec.md", 6, 6)),
                        new Code("LinksGate", new Span("specs/check/spec.md", 6, 6)),
                        new Code("Gate", new Span("specs/check/spec.md", 6, 6))),
                    new Span("specs/check/spec.md", 6, 6))));
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(
                Set.of("GateResult", "LinksGate", "Gate", "ExampleGate", "OldGate"),
                Map.of("Gate", new Span("src/Gate.java", 3, 9)),
                Set.of(),
                true),
            new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
            List::of);

    Graph coded = facts.coded(graph, _ -> Optional.of(spec));

    assertThat(coded.nodes())
        .contains(
            new Node(
                CanonicalId.namespaced("", "code", "Gate"),
                NodeKind.CODE_SYMBOL,
                "code",
                new Span("src/Gate.java", 3, 9)))
        .noneMatch(node -> node.id().equals(CanonicalId.namespaced("", "code", "LinksGate")));
    assertThat(coded.edges())
        .containsExactly(
            new Edge(
                new CanonicalId("check#requirement:links"),
                EdgeKind.MENTIONS,
                CanonicalId.namespaced("", "code", "Gate"),
                new Span("specs/check/spec.md", 6, 6),
                "Gate",
                "Gate"),
            new Edge(
                new CanonicalId("check#requirement:links"),
                EdgeKind.MENTIONS,
                CanonicalId.namespaced("", "code", "LinksGate"),
                new Span("specs/check/spec.md", 6, 6),
                "LinksGate",
                "LinksGate",
                false,
                new TreeMap<>()));
  }

  @Test
  void backtickedCommandPathOrExemptWordGivesNoEdge() {
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("check#requirement:links"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("specs/check/spec.md", 3, 4))),
            List.of(),
            List.of());
    DocumentTree spec =
        new DocumentTree(
            "specs/check/spec.md",
            Optional.empty(),
            List.of(
                new Passage(
                    List.of(
                        new Code("hodos check links", new Span("specs/check/spec.md", 4, 4)),
                        new Code("docs/README.md", new Span("specs/check/spec.md", 4, 4)),
                        new Code("Class", new Span("specs/check/spec.md", 4, 4))),
                    new Span("specs/check/spec.md", 4, 4))));
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of("Class"), Map.of(), Set.of(), true),
            new SourceCode(
                List.of("src"),
                new TreeMap<>(),
                new TreeMap<>(Map.of("Class", "a commit trailer's name"))),
            List::of);

    assertThat(facts.coded(graph, _ -> Optional.of(spec)).edges()).isEmpty();
  }

  @Test
  void treeWithNoSourceRootGivesNoCodeSymbolKindAndNoMentionButItsGovernsEdges() {
    Node check =
        new Node(
            new CanonicalId("check#capability:check"),
            NodeKind.CAPABILITY,
            "spec",
            new Span("specs/check/spec.md", 1, 4));
    Node links =
        new Node(
            new CanonicalId("check#requirement:links"),
            NodeKind.REQUIREMENT,
            "spec",
            new Span("specs/check/spec.md", 3, 4));
    DocumentTree spec =
        new DocumentTree(
            "specs/check/spec.md",
            Optional.empty(),
            List.of(
                new Passage(
                    List.of(new Code("AppLayout", new Span("specs/check/spec.md", 4, 4))),
                    new Span("specs/check/spec.md", 4, 4))));
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of("AppLayout"), Map.of(), Set.of(), false),
            new SourceCode(
                List.of("src/main/java"),
                new TreeMap<>(Map.of("check", List.of("gone/**"))),
                new TreeMap<>()),
            List::of);

    assertThat(facts.kinds()).isEmpty();
    assertThat(
            facts
                .coded(
                    new Graph(List.of(check, links), List.of(), List.of()), _ -> Optional.of(spec))
                .edges())
        .extracting(Edge::kind)
        .containsExactly(EdgeKind.GOVERNS);
  }

  @Test
  void governsGlobGivesOneEdgeFromItsCapabilityResolvedOnlyWhenSomeFileMatches() {
    Node check =
        new Node(
            new CanonicalId("check#capability:check"),
            NodeKind.CAPABILITY,
            "spec",
            new Span("specs/check/spec.md", 1, 1));
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of(), Map.of(), Set.of("check/src/**"), true),
            new SourceCode(
                List.of("src"),
                new TreeMap<>(Map.of("check", List.of("check/src/**", "gone/**"))),
                new TreeMap<>()),
            List::of);

    assertThat(
            facts
                .coded(new Graph(List.of(check), List.of(), List.of()), _ -> Optional.empty())
                .edges())
        .containsExactly(
            new Edge(
                check.id(),
                EdgeKind.GOVERNS,
                CanonicalId.namespaced("", "glob", "check/src/**"),
                check.span(),
                "check/src/**",
                "check/src/**"),
            new Edge(
                check.id(),
                EdgeKind.GOVERNS,
                CanonicalId.namespaced("", "glob", "gone/**"),
                check.span(),
                "gone/**",
                "gone/**",
                false,
                new TreeMap<>()));
  }

  @Test
  void governsKeyNamingNoCapabilityFailsNamingTheKeyAndTheCapabilities() {
    Node check =
        new Node(
            new CanonicalId("check#capability:check"),
            NodeKind.CAPABILITY,
            "spec",
            new Span("specs/check/spec.md", 1, 1));
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of(), Map.of(), Set.of("nav/**"), true),
            new SourceCode(
                List.of("src"), new TreeMap<>(Map.of("nav", List.of("nav/**"))), new TreeMap<>()),
            List::of);
    Graph graph = new Graph(List.of(check), List.of(), List.of());

    assertThatThrownBy(() -> facts.coded(graph, _ -> Optional.empty()))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            "hodos.yml: key `code.governs.nav` names no capability; the capabilities are: check");
  }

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
                Set.of(), Map.of("Cart", new Span("src/Cart.java", 4, 20)), Set.of(), true),
            new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
            () ->
                List.of(new SourceMention("ABC-42", "", new Span("src/Cart.java", 3, 3), "Cart")));

    Graph coded =
        facts.coded(new Graph(List.of(requirement), List.of(), List.of()), _ -> Optional.empty());

    assertThat(coded.nodes())
        .contains(
            new Node(
                CanonicalId.namespaced("", "code", "Cart"),
                NodeKind.CODE_SYMBOL,
                "code",
                new Span("src/Cart.java", 4, 20)));
    assertThat(coded.edges())
        .containsExactly(
            new Edge(
                CanonicalId.namespaced("", "code", "Cart"),
                EdgeKind.REALIZES,
                requirement.id(),
                new Span("src/Cart.java", 3, 3),
                "ABC-42",
                "ABC-42"));
  }

  @Test
  void anIdNoSpecDefinesIsAnUnresolvedEdge() {
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of(), Map.of(), Set.of(), true),
            new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
            () ->
                List.of(new SourceMention("ABC-99", "", new Span("src/Cart.java", 7, 7), "Cart")));

    Graph coded = facts.coded(new Graph(List.of(), List.of(), List.of()), _ -> Optional.empty());

    assertThat(coded.edges())
        .containsExactly(
            new Edge(
                CanonicalId.namespaced("", "code", "Cart"),
                EdgeKind.REALIZES,
                CanonicalId.namespaced("", "id", "ABC-99"),
                new Span("src/Cart.java", 7, 7),
                "ABC-99",
                "ABC-99",
                false,
                new TreeMap<>()));
  }

  @Test
  void anIdOnlyOneOfTwoRequirementsDeclaresIsRealizedAndResolved() {
    Node wanted = requirement("ABC-42");
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of(), Map.of(), Set.of(), true),
            new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
            () ->
                List.of(new SourceMention("ABC-42", "", new Span("src/Cart.java", 3, 3), "Cart")));

    Graph coded =
        facts.coded(
            new Graph(List.of(wanted, requirement("ABC-43")), List.of(), List.of()),
            _ -> Optional.empty());

    assertThat(coded.edges())
        .singleElement()
        .satisfies(edge -> {
          assertThat(edge.to()).isEqualTo(wanted.id());
          assertThat(edge.resolved()).isTrue();
        });
  }

  @Test
  void anIdWithItsNamespaceMatchesOnlyTheDeclarationOfThatNamespace() {
    Node wanted = requirement("ABC-42");
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of(), Map.of(), Set.of(), true),
            new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>()),
            () ->
                List.of(
                    new SourceMention(
                        "ABC-42", "requirement", new Span("src/Cart.java", 3, 3), "Cart")));

    Graph coded =
        facts.coded(
            new Graph(
                List.of(
                    wanted,
                    new Node(
                        CanonicalId.namespaced("specs/other.md", "x:requirement", "ABC-42"),
                        NodeKind.REQUIREMENT,
                        "spec",
                        new Span("specs/other.md", 1, 2))),
                List.of(),
                List.of()),
            _ -> Optional.empty());

    assertThat(coded.edges())
        .singleElement()
        .satisfies(edge -> {
          assertThat(edge.to()).isEqualTo(wanted.id());
          assertThat(edge.resolved()).isTrue();
        });
  }

  private static Node requirement(String id) {
    return new Node(
        CanonicalId.namespaced("specs/shop.md", "requirement", id),
        NodeKind.REQUIREMENT,
        "spec",
        new Span("specs/shop.md", 3, 9));
  }

  @Test
  void governsKeyNamingOnlyRequirementFailsAsNamingNoCapability() {
    CodeFacts facts =
        new CodeFacts(
            new FakeSymbols(Set.of(), Map.of(), Set.of(), true),
            new SourceCode(
                List.of("src"), new TreeMap<>(Map.of("check", List.of("a/**"))), new TreeMap<>()),
            List::of);
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("check#requirement:check"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("specs/check/spec.md", 1, 1))),
            List.of(),
            List.of());

    assertThatThrownBy(() -> facts.coded(graph, _ -> Optional.empty()))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("key `code.governs.check` names no capability");
  }

  @Test
  void sourceFileThatDoesNotParseIsReportedOnlyWhenTheTreeHasSourceRoot() {
    Diagnostic unparsed =
        new Diagnostic(Diagnostic.UNPARSED_SOURCE, "A.java", List.of(new Span("src/A.java", 1, 1)));
    SourceCode source = new SourceCode(List.of("src"), new TreeMap<>(), new TreeMap<>());
    Graph none = new Graph(List.of(), List.of(), List.of());

    assertThat(
            new CodeFacts(
                    new FakeSymbols(Set.of(), Map.of(), Set.of(), true, List.of(unparsed)),
                    source,
                    List::of)
                .coded(none, _ -> Optional.empty())
                .diagnostics())
        .containsExactly(unparsed);
    assertThat(
            new CodeFacts(
                    new FakeSymbols(Set.of(), Map.of(), Set.of(), false, List.of(unparsed)),
                    source,
                    List::of)
                .coded(none, _ -> Optional.empty())
                .diagnostics())
        .isEmpty();
  }
}
