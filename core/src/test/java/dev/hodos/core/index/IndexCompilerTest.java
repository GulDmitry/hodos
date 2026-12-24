package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class IndexCompilerTest {

  @Test
  void requirementGetsItsAnchorTokensAndSummaryFromItsOwnProseNotItsScenarios() {
    String file = "specs/check/spec.md";
    SortedMap<String, String> title = new TreeMap<>();
    title.put("title", "Gates read trees");
    Graph graph =
        new Graph(
            List.of(
                new Node(new CanonicalId(file), NodeKind.DOCUMENT, "spec", new Span(file, 1, 8)),
                new Node(
                    new CanonicalId("check#capability:check"),
                    NodeKind.CAPABILITY,
                    "spec",
                    new Span(file, 1, 8)),
                new Node(
                    new CanonicalId(file + "#check-specification"),
                    NodeKind.SECTION,
                    "spec",
                    new Span(file, 1, 1)),
                new Node(
                    new CanonicalId(file + "#requirement-gates-read-trees"),
                    NodeKind.SECTION,
                    "spec",
                    new Span(file, 3, 3)),
                new Node(
                    new CanonicalId("check#requirement:gates-read-trees"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(file, 3, 8),
                    title),
                new Node(
                    new CanonicalId("check#requirement:gates-read-trees/pure"),
                    NodeKind.SCENARIO,
                    "spec",
                    new Span(file, 6, 8))),
            List.of(
                new Edge(
                    new CanonicalId(file),
                    EdgeKind.LINKS,
                    new CanonicalId("docs/a.md"),
                    new Span(file, 4, 4),
                    "docs/a.md",
                    "why")),
            List.of());
    DocumentTree page =
        new DocumentTree(
            file,
            Optional.empty(),
            List.of(
                new Heading(
                    3,
                    List.of(new Text("Requirement: Gates read trees", new Span(file, 3, 3))),
                    new Span(file, 3, 3)),
                new Passage(
                    List.of(
                        new Text("Gates are pure.\nA gate SHALL read ", new Span(file, 4, 5)),
                        new Code("SpecTree", new Span(file, 5, 5)),
                        new Text(" alone (", new Span(file, 5, 5)),
                        new Link(
                            "docs/a.md",
                            List.of(new Text("why", new Span(file, 5, 5))),
                            new Span(file, 5, 5)),
                        new Text(").", new Span(file, 5, 5))),
                    new Span(file, 4, 5)),
                new ListItem(
                    List.of(
                        new Passage(
                            List.of(new Text("A scenario MUST hold.", new Span(file, 7, 7))),
                            new Span(file, 7, 7))),
                    new Span(file, 7, 7))));
    String text =
        """
        # check Specification

        ### Requirement: Gates read trees
        Gates are pure.
        A gate SHALL read `SpecTree` alone ([why](docs/a.md)).
        #### Scenario: Pure
        - A scenario MUST hold.

        """;

    Index index =
        new IndexCompiler(new Summary(200))
            .compile(
                new FakeSpecTree(graph, Map.of(file, page), Map.of(file, text)),
                IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));

    assertThat(index.nodes())
        .extracting(IndexNode::id, IndexNode::anchor, IndexNode::tokens, IndexNode::summary)
        .containsExactly(
            tuple("check#capability:check", "check-specification", 43, ""),
            tuple(
                "check#requirement:gates-read-trees",
                "requirement-gates-read-trees",
                38,
                "check: A gate SHALL read `SpecTree` alone (why)."),
            tuple("check#requirement:gates-read-trees/pure", "", 11, ""),
            tuple(file, "", 43, ""));
    assertThat(index.edges())
        .containsExactly(
            new IndexEdge(file, EdgeKind.LINKS, "docs/a.md", new Span(file, 4, 4), "why", true));
  }

  @Test
  void requirementIsPrefixedByTheCapabilityOfItsOwnFileOrItsScopeAndEndsAtItsScenario() {
    String links = "specs/links/spec.md";
    String other = "specs/other/spec.md";
    SortedMap<String, String> reach = new TreeMap<>();
    reach.put("title", "Reach");
    SortedMap<String, String> pure = new TreeMap<>();
    pure.put("title", "Pure");
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("links#adr:one"),
                    NodeKind.DECISION,
                    "spec",
                    new Span(links, 2, 2)),
                new Node(
                    new CanonicalId("links#capability:links"),
                    NodeKind.CAPABILITY,
                    "spec",
                    new Span(links, 1, 4)),
                new Node(
                    new CanonicalId("links#requirement:reach"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(links, 3, 4),
                    reach),
                new Node(
                    new CanonicalId("other#requirement:pure"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(other, 1, 4),
                    pure),
                new Node(
                    new CanonicalId("other#requirement:pure/holds"),
                    NodeKind.SCENARIO,
                    "spec",
                    new Span(other, 3, 4))),
            List.of(),
            List.of());
    DocumentTree linksPage =
        new DocumentTree(
            links,
            Optional.empty(),
            List.of(
                new Passage(
                    List.of(new Text("A link SHALL reach a file.", new Span(links, 4, 4))),
                    new Span(links, 4, 4))));
    DocumentTree otherPage =
        new DocumentTree(
            other,
            Optional.empty(),
            List.of(
                new Passage(
                    List.of(new Text("Gates are pure.", new Span(other, 2, 2))),
                    new Span(other, 2, 2)),
                new Passage(
                    List.of(new Text("It MUST hold.", new Span(other, 4, 4))),
                    new Span(other, 4, 4))));

    Index index =
        new IndexCompiler(new Summary(200))
            .compile(
                new FakeSpecTree(
                    graph,
                    Map.of(links, linksPage, other, otherPage),
                    Map.of(
                        links,
                        """
                        # links
                        An ADR.
                        ### Requirement: Reach
                        A link SHALL reach a file.
                        """,
                        other,
                        """
                        ### Requirement: Pure
                        Gates are pure.
                        #### Scenario: Holds
                        It MUST hold.
                        """)),
                IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));

    assertThat(index.nodes())
        .extracting(IndexNode::id, IndexNode::tokens, IndexNode::summary)
        .containsExactly(
            tuple("links#adr:one", 2, ""),
            tuple("links#capability:links", 17, ""),
            tuple("links#requirement:reach", 13, "links: A link SHALL reach a file."),
            tuple("other#requirement:pure", 18, "other: Pure"),
            tuple("other#requirement:pure/holds", 9, ""));
  }

  @Test
  void cutSummaryKeepsCodeSpanWholeAndEndsBeforeTheLinkItWouldSplit() {
    String file = "specs/check/spec.md";
    SortedMap<String, String> title = new TreeMap<>();
    title.put("title", "Gates");
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("check#requirement:gates"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(file, 1, 2),
                    title)),
            List.of(),
            List.of());
    DocumentTree page =
        new DocumentTree(
            file,
            Optional.empty(),
            List.of(
                new Passage(
                    List.of(
                        new Text("A gate SHALL read ", new Span(file, 2, 2)),
                        new Code("a. b", new Span(file, 2, 2)),
                        new Text(" ", new Span(file, 2, 2)),
                        new Link(
                            "a.md",
                            List.of(new Text("only the tree", new Span(file, 2, 2))),
                            new Span(file, 2, 2)),
                        new Text(" it.", new Span(file, 2, 2))),
                    new Span(file, 2, 2))));

    Index index =
        new IndexCompiler(new Summary(30))
            .compile(
                new FakeSpecTree(graph, Map.of(file, page), Map.of()),
                IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));

    assertThat(index.nodes())
        .extracting(IndexNode::summary)
        .containsExactly("check: A gate SHALL read `a. b`");
  }

  @Test
  void summaryFieldTheProfileNamesIsTheSummaryOfItsNode() {
    SortedMap<String, String> requirement = new TreeMap<>();
    requirement.put("title", "Gates");
    requirement.put("summary", "Gates read one tree.");
    SortedMap<String, String> capability = new TreeMap<>();
    capability.put("summary", "Reads trees.");
    String file = "README.md";
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("check#capability:check"),
                    NodeKind.CAPABILITY,
                    "spec",
                    new Span(file, 1, 1),
                    capability),
                new Node(
                    new CanonicalId("check#requirement:gates"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(file, 2, 2),
                    requirement)),
            List.of(),
            List.of());

    Index index =
        new IndexCompiler(new Summary(200))
            .compile(
                new FakeSpecTree(graph, Map.of(), Map.of()),
                IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));

    assertThat(index.nodes())
        .extracting(IndexNode::summary)
        .containsExactly("Reads trees.", "check: Gates read one tree.");
  }

  @Test
  void termNodeGivesTermWithItsNameAliasesAndDefiningNode() {
    String file = "glossary.md";
    SortedMap<String, String> cart = new TreeMap<>();
    cart.put("title", "cart");
    cart.put("aliases", "basket, , `trolley`");
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("shop#term:cart"),
                    NodeKind.TERM,
                    "spec",
                    new Span(file, 1, 1),
                    cart),
                new Node(
                    new CanonicalId("shop#requirement:pay"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(file, 2, 2),
                    cart)),
            List.of(),
            List.of());

    Index index =
        new IndexCompiler(new Summary(200))
            .compile(
                new FakeSpecTree(graph, Map.of(), Map.of()),
                IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));

    assertThat(index.terms())
        .containsExactly(new IndexTerm("cart", List.of("basket", "trolley"), "shop#term:cart"));
  }

  @Test
  void postingsWeighCodeAnchorsAndLeaveOutTheLinesOfNestedNodes() {
    String file = "specs/check/spec.md";
    SortedMap<String, String> title = new TreeMap<>();
    title.put("title", "Gates");
    Graph graph =
        new Graph(
            List.of(
                new Node(new CanonicalId(file), NodeKind.DOCUMENT, "spec", new Span(file, 1, 6)),
                new Node(
                    new CanonicalId("check#requirement:gates"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(file, 1, 5),
                    title),
                new Node(
                    new CanonicalId("check#requirement:gates/pure"),
                    NodeKind.SCENARIO,
                    "spec",
                    new Span(file, 4, 5))),
            List.of(),
            List.of());
    String text =
        """
        ### Requirement: Gates
        A gate SHALL read `SpecTree`.

        #### Scenario: Pure
        - it stays pure
        See the footer.
        """;

    Index index =
        new IndexCompiler(new Summary(200))
            .compile(
                new FakeSpecTree(graph, Map.of(), Map.of(file, text)),
                IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));

    assertThat(index.postings().lengths())
        .containsExactlyInAnyOrderEntriesOf(
            Map.of(file, 15, "check#requirement:gates", 16, "check#requirement:gates/pure", 17));
    assertThat(index.postings().words().get("spectree"))
        .containsExactlyInAnyOrderEntriesOf(Map.of("check#requirement:gates", 3));
  }

  @Test
  void governsGlobOfCapabilityGivesOneRouteAndNoOtherGovernsEdgeDoes() {
    String file = "specs/check/spec.md";
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("check#capability:check"),
                    NodeKind.CAPABILITY,
                    "spec",
                    new Span(file, 1, 1)),
                new Node(
                    new CanonicalId("check#requirement:gates"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span(file, 2, 2))),
            List.of(
                new Edge(
                    new CanonicalId("check#capability:check"),
                    EdgeKind.GOVERNS,
                    CanonicalId.namespaced("", "glob", "check/**"),
                    new Span(file, 1, 1),
                    "check/**",
                    "check/**"),
                new Edge(
                    new CanonicalId("check#capability:check"),
                    EdgeKind.GOVERNS,
                    new CanonicalId("check#requirement:gates"),
                    new Span(file, 1, 1),
                    "gates",
                    "gates"),
                new Edge(
                    new CanonicalId("check#requirement:gates"),
                    EdgeKind.GOVERNS,
                    CanonicalId.namespaced("", "glob", "core/**"),
                    new Span(file, 2, 2),
                    "core/**",
                    "core/**")),
            List.of());

    Index index =
        new IndexCompiler(new Summary(200))
            .compile(
                new FakeSpecTree(graph, Map.of(), Map.of()),
                IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>()));

    assertThat(index.routes()).containsExactly(new Route("check/**", "check#capability:check"));
  }
}
