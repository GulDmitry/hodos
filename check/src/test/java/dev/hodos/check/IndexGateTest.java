package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class IndexGateTest {

  private final IndexGate gate = new IndexGate(List.of("dialect/specs/README.md"));

  @Test
  void specTheIndexDoesNotLinkIsNamedByItsCapability() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("graph#capability:graph"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/graph/spec.md", 1, 30),
                    Map.of("purpose", "Holds the graph."))
                .node(
                    new CanonicalId("nav#capability:nav"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/nav/spec.md", 1, 30),
                    Map.of("purpose", "Holds the\nwalk."))
                .link(
                    "dialect/specs/README.md",
                    7,
                    "graph/spec.md#purpose",
                    "dialect/specs/graph/spec.md#purpose")
                .link("dialect/specs/README.md", 3, "nav/spec.md", "dialect/specs/nav/spec.md")
                .mention("dialect/specs/README.md", 7, "dialect/specs/nav/spec.md")
                .link("dialect/specs/other.md", 7, "nav/spec.md", "dialect/specs/nav/spec.md")
                .node(
                    new CanonicalId("index#requirement:a-row"),
                    NodeKind.REQUIREMENT,
                    new Span("dialect/specs/index/spec.md", 8, 9))
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY),
            Map.of(
                "dialect/specs/README.md",
                new TestDocumentBuilder("dialect/specs/README.md")
                    .passage(3, "Read [nav](nav/spec.md) last.")
                    .table(
                        5,
                        "capability | Purpose",
                        "[graph](graph/spec.md#purpose) | Holds the graph.")
                    .table(9, "mark | means", "built | a code anchor is named")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "index",
                "dialect/specs/nav/spec.md",
                1,
                "capability `nav#capability:nav` is listed by no row of the index"
                    + " `dialect/specs/README.md`"));
  }

  @Test
  void capabilityListedTwiceIsNamedWithBothRows() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("graph#capability:graph"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/graph/spec.md", 1, 30))
                .link("dialect/specs/README.md", 7, "graph/spec.md", "dialect/specs/graph/spec.md")
                .link("dialect/specs/README.md", 8, "graph/spec.md", "dialect/specs/graph/spec.md")
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY),
            Map.of(
                "dialect/specs/README.md",
                new TestDocumentBuilder("dialect/specs/README.md")
                    .table(
                        5,
                        "capability | Purpose",
                        "[graph](graph/spec.md) | Holds the one typed graph every gate reads.",
                        "[graph](graph/spec.md) | Holds the typed graph")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "index",
                "dialect/specs/README.md",
                7,
                "capability `graph#capability:graph` is listed by 2 rows: `graph | Holds the one"
                    + " typed …`, `graph | Holds the typed graph`"));
  }

  @Test
  void purposeDifferingFromItsIndexRowNamesTheCapability() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("graph#capability:graph"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/graph/spec.md", 1, 30),
                    Map.of("purpose", "Holds the graph every gate reads."))
                .node(
                    new CanonicalId("nav#capability:nav"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/nav/spec.md", 1, 30),
                    Map.of("purpose", "Holds the\nwalk."))
                .node(
                    new CanonicalId("index#capability:index"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/index/spec.md", 1, 30),
                    Map.of("purpose", "Holds the index."))
                .link("dialect/specs/README.md", 7, "graph/spec.md", "dialect/specs/graph/spec.md")
                .link("dialect/specs/README.md", 8, "nav/spec.md", "dialect/specs/nav/spec.md")
                .link("dialect/specs/README.md", 9, "index/spec.md", "dialect/specs/index/spec.md")
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY),
            Map.of(
                "dialect/specs/README.md",
                new TestDocumentBuilder("dialect/specs/README.md")
                    .table(
                        5,
                        "capability | Purpose",
                        "[graph](graph/spec.md) | Holds the graph every `check` reads.",
                        "[nav](nav/spec.md) | Holds the `walk`.",
                        "[index](index/spec.md)")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "index",
                "dialect/specs/README.md",
                7,
                "row of capability `graph#capability:graph` holds a Purpose other than its"
                    + " spec's"));
  }

  @Test
  void rowLinkingNoCapabilityIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .link("dialect/specs/README.md", 7, "../../docs/x.md", "docs/x.md")
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY),
            Map.of(
                "dialect/specs/README.md",
                new TestDocumentBuilder("dialect/specs/README.md")
                    .table(5, "Purpose", "[notes](../../docs/x.md)")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "index",
                "dialect/specs/README.md",
                7,
                "row `notes` of the index links no capability"));
  }

  @Test
  void noIndexConfiguredGivesNothingAndOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("graph#capability:graph"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/graph/spec.md", 1, 30))
                .build(),
            Set.of());

    assertThat(new IndexGate(List.of()).run(tree))
        .isEqualTo(
            new GateResult(
                List.of(),
                List.of("no index page is configured, so no capability was checked against one")));
  }

  @Test
  void indexThatIsNoPageGivesNothingAndOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("graph#capability:graph"),
                    NodeKind.CAPABILITY,
                    new Span("dialect/specs/graph/spec.md", 1, 30))
                .build(),
            Set.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(), List.of("index `dialect/specs/README.md` is no page of the tree")));
  }

  @Test
  void theGateIsNamedIndex() {
    assertThat(gate.id()).isEqualTo("index");
  }

  @Test
  void capabilityIsListedByItsOwnStoresIndexNotByTheOtherStores() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("business/a/index.md")
                .document("business/b/index.md")
                .node(
                    new CanonicalId("cart#capability:cart"),
                    NodeKind.CAPABILITY,
                    new Span("business/a/cart/spec.md", 1, 30))
                .link("business/a/index.md", 7, "cart/spec.md", "business/a/cart/spec.md")
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY),
            Map.of(
                "business/a/index.md",
                new TestDocumentBuilder("business/a/index.md")
                    .table(5, "Purpose", "[cart](cart/spec.md)")
                    .build(),
                "business/b/index.md",
                new TestDocumentBuilder("business/b/index.md").table(5, "Purpose", "none").build()),
            Map.of());

    assertThat(new IndexGate(List.of("business/*/index.md")).run(tree).findings())
        .extracting(Finding::message)
        .containsExactly("row `none` of the index links no capability");
  }

  @Test
  void capabilityListedOnlyByAnotherStoresIndexIsNamedAsListedByNoRow() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("business/a/index.md")
                .document("business/b/index.md")
                .node(
                    new CanonicalId("cart#capability:cart"),
                    NodeKind.CAPABILITY,
                    new Span("business/a/cart/spec.md", 1, 30))
                .link("business/b/index.md", 7, "../a/cart/spec.md", "business/a/cart/spec.md")
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY),
            Map.of(
                "business/a/index.md",
                new TestDocumentBuilder("business/a/index.md").table(5, "Purpose", "none").build(),
                "business/b/index.md",
                new TestDocumentBuilder("business/b/index.md")
                    .table(5, "Purpose", "[cart](../a/cart/spec.md)")
                    .build()),
            Map.of());

    assertThat(new IndexGate(List.of("business/*/index.md")).run(tree).findings())
        .extracting(Finding::message)
        .containsExactlyInAnyOrder(
            "row `none` of the index links no capability",
            "capability `cart#capability:cart` is listed by no row of the index"
                + " `business/a/index.md`, `business/b/index.md`");
  }
}
