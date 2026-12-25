package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Navigability;
import dev.hodos.core.config.Reach;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NavigabilityGateTest {

  @Test
  void oneTextLinkedTwiceToTwoFilesGivesOneAdvisoryFindingNamingThePageAndBothTargets() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("README.md")
                .document("a.md")
                .document("b.md")
                .edge(
                    new Edge(
                        new CanonicalId("README.md"),
                        EdgeKind.LINKS,
                        new CanonicalId("b.md"),
                        new Span("README.md", 3, 3),
                        "b.md",
                        "Details"))
                .edge(
                    new Edge(
                        new CanonicalId("README.md"),
                        EdgeKind.LINKS,
                        new CanonicalId("a.md#usage"),
                        new Span("README.md", 5, 5),
                        "a.md#usage",
                        "details"))
                .edge(
                    new Edge(
                        new CanonicalId("README.md"),
                        EdgeKind.LINKS,
                        new CanonicalId("a.md"),
                        new Span("README.md", 7, 7),
                        "a.md",
                        "usage"))
                .edge(
                    new Edge(
                        new CanonicalId("README.md"),
                        EdgeKind.LINKS,
                        new CanonicalId("a.md#usage"),
                        new Span("README.md", 9, 9),
                        "a.md#usage",
                        "usage"))
                .edge(
                    new Edge(
                        new CanonicalId("README.md"),
                        EdgeKind.LINKS,
                        new CanonicalId("a.md"),
                        new Span("README.md", 11, 11),
                        "a.md",
                        " "))
                .edge(
                    new Edge(
                        new CanonicalId("README.md"),
                        EdgeKind.LINKS,
                        new CanonicalId("b.md"),
                        new Span("README.md", 12, 12),
                        "b.md",
                        " "))
                .build(),
            Set.of());

    GateResult result =
        new NavigabilityGate(
                new Reach(
                    List.of("AGENTS.md"),
                    Optional.empty(),
                    List.of(),
                    List.of("README.md"),
                    new Navigability(false, 50)))
            .run(tree);

    assertThat(result)
        .isEqualTo(
            new GateResult(
                List.of(
                    new Finding(
                        "navigability",
                        "README.md",
                        3,
                        "link text `details` leads to 2 files on one page: `a.md`, `b.md`",
                        true)),
                List.of(
                    "the profile gives no requirements, so no requirement's depth was measured")));
  }

  @Test
  void requirementReachedOnlyThroughTwoPagesGivesOneFindingNamingItAndDepthTwo() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("README.md")
                .document("guide.md")
                .document("specs/pay.md")
                .document("specs/ship.md")
                .node(
                    CanonicalId.declared("specs/pay.md", "settle"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pay.md", 4, 6))
                .node(
                    CanonicalId.declared("specs/ship.md", "send"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/ship.md", 4, 6))
                .node(
                    CanonicalId.declared("README.md", "home"),
                    NodeKind.REQUIREMENT,
                    new Span("README.md", 8, 9))
                .link("README.md", 3, "guide.md", "guide.md")
                .link("README.md", 4, "specs/ship.md", "specs/ship.md")
                .link("guide.md", 2, "specs/pay.md", "specs/pay.md")
                .link("specs/ship.md", 9, "pay.md#settle", "specs/pay.md#settle")
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    GateResult result =
        new NavigabilityGate(
                new Reach(
                    List.of("AGENTS.md"),
                    Optional.empty(),
                    List.of(),
                    List.of("README.md"),
                    new Navigability(false, 50)))
            .run(tree);

    assertThat(result.findings())
        .containsExactly(
            new Finding(
                "navigability",
                "specs/pay.md",
                4,
                "requirement `specs/pay.md#settle` is 2 links from the index `README.md`",
                true));
  }

  @Test
  void lintSetGatingGivesItsFindingNotAdvisory() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("README.md")
                .document("a.md")
                .document("b.md")
                .link("README.md", 3, "a.md", "a.md")
                .link("README.md", 4, "b.md", "b.md")
                .build(),
            Set.of());

    GateResult result =
        new NavigabilityGate(
                new Reach(
                    List.of("AGENTS.md"),
                    Optional.empty(),
                    List.of(),
                    List.of("README.md"),
                    new Navigability(true, 1)))
            .run(tree);

    assertThat(result.findings())
        .containsExactly(
            new Finding(
                "navigability",
                "README.md",
                1,
                "index page `README.md` links 2 targets, past its fan-out budget of 1"));
  }

  @Test
  void indexPagePastItsFanOutBudgetIsNamedWithItsCount() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("README.md")
                .document("guide.md")
                .document("a.md")
                .document("b.md")
                .document("c.md")
                .document("docs/x.md")
                .document("docs/y.md")
                .document("docs/z.md")
                .link("README.md", 3, "a.md", "a.md")
                .link("README.md", 4, "b.md#usage", "b.md#usage")
                .link("README.md", 5, "b.md", "b.md")
                .link("README.md", 6, "docs/", "docs/")
                .link("README.md", 7, "#top", "README.md#top")
                .mention("README.md", 8, "c.md")
                .link("guide.md", 2, "a.md", "a.md")
                .link("guide.md", 3, "b.md", "b.md")
                .link("guide.md", 4, "c.md", "c.md")
                .build(),
            Set.of());

    GateResult result =
        new NavigabilityGate(
                new Reach(
                    List.of("AGENTS.md"),
                    Optional.empty(),
                    List.of(),
                    List.of("README.md"),
                    new Navigability(false, 2)))
            .run(tree);

    assertThat(result.findings())
        .containsExactly(
            new Finding(
                "navigability",
                "README.md",
                1,
                "index page `README.md` links 3 targets, past its fan-out budget of 2",
                true));
  }

  @Test
  void treeWithNoIndexConfiguredIsMeasuredFromItsRootsAndSaysSo() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("AGENTS.md")
                .document("guide.md")
                .document("specs/pay.md")
                .node(
                    CanonicalId.declared("specs/pay.md", "settle"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pay.md", 4, 6))
                .link("AGENTS.md", 3, "guide.md", "guide.md")
                .link("guide.md", 2, "specs/pay.md", "specs/pay.md")
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    GateResult result =
        new NavigabilityGate(
                new Reach(
                    List.of("AGENTS.md"),
                    Optional.empty(),
                    List.of(),
                    List.of(),
                    new Navigability(false, 1)))
            .run(tree);

    assertThat(result)
        .isEqualTo(
            new GateResult(
                List.of(
                    new Finding(
                        "navigability",
                        "specs/pay.md",
                        4,
                        "requirement `specs/pay.md#settle` is 2 links from the index `AGENTS.md`",
                        true)),
                List.of(
                    "no index page is configured, so depth and fan-out are counted"
                        + " from the roots")));
  }

  @Test
  void theGateIsNamedNavigability() {
    assertThat(
            new NavigabilityGate(
                    new Reach(
                        List.of("README.md"),
                        Optional.empty(),
                        List.of(),
                        List.of(),
                        new Navigability(false, 50)))
                .id())
        .isEqualTo("navigability");
  }

  @Test
  void indexNamingNoDocumentIsSaidInOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(new TestGraphBuilder().document("README.md").build(), Set.of());

    GateResult result =
        new NavigabilityGate(
                new Reach(
                    List.of("README.md"),
                    Optional.empty(),
                    List.of(),
                    List.of("specs/README.md"),
                    new Navigability(false, 50)))
            .run(tree);

    assertThat(result.notices())
        .contains("`specs/README.md` matches no document, so nothing was measured from it");
  }

  @Test
  void requirementOneLinkFromItsStoresIndexHasDepthOne() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("business/a/index.md")
                .document("business/b/index.md")
                .document("business/a/cart/spec.md")
                .document("business/b/pay/spec.md")
                .node(
                    CanonicalId.declared("business/a/cart/spec.md", "hold"),
                    NodeKind.REQUIREMENT,
                    new Span("business/a/cart/spec.md", 4, 6))
                .node(
                    CanonicalId.declared("business/b/pay/spec.md", "settle"),
                    NodeKind.REQUIREMENT,
                    new Span("business/b/pay/spec.md", 4, 6))
                .link("business/a/index.md", 3, "cart/spec.md", "business/a/cart/spec.md")
                .link("business/b/index.md", 3, "pay/spec.md", "business/b/pay/spec.md")
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    GateResult result =
        new NavigabilityGate(
                new Reach(
                    List.of("AGENTS.md"),
                    Optional.empty(),
                    List.of(),
                    List.of("business/*/index.md"),
                    new Navigability(true, 50)))
            .run(tree);

    assertThat(result).isEqualTo(new GateResult(List.of(), List.of()));
  }
}
