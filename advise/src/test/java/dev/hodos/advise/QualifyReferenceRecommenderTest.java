package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class QualifyReferenceRecommenderTest {

  @Test
  void bareSectionNumberTwoFoldersDeclareMentionedFortyTimesIsAdvisedItsQualifiedForm() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 50)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .node("shipping/spec.md", "§7", NodeKind.SECTION, 2, 3);
    IntStream.rangeClosed(1, 40)
        .forEach(line ->
            graph.written("decisions/d1.md", line, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7"));

    List<Recommendation> advised =
        new QualifyReferenceRecommender()
            .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of());

    assertThat(advised)
        .extracting(Recommendation::kind, Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                "qualify-reference",
                List.of("decisions/d1.md", "billing/spec.md#§7"),
                "write the 40 mentions of `§7` in `decisions/d1.md` as `billing §7`:"
                    + " `shipping/spec.md` declares `§7` too"));
  }

  @Test
  void sectionNumberTwoFilesOfOneFolderDeclareIsAdvisedTheFormNamingTheFile() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 5)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .node("billing/rules.md", "§7", NodeKind.SECTION, 2, 3)
            .written("decisions/d1.md", 2, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7");

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::change)
        .containsExactly(
            "write the 1 mentions of `§7` in `decisions/d1.md` as `billing/spec §7`:"
                + " `billing/rules.md` declares `§7` too");
  }

  @Test
  void bareNamespacedSectionTwoFoldersDeclareIsAdvisedTheFormNamingTheFileOfItsOwner() {
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("billing#section:2"),
                    NodeKind.SECTION,
                    "spec",
                    new Span("billing/01-overview.md", 11, 17)),
                new Node(
                    new CanonicalId("shipping#section:2"),
                    NodeKind.SECTION,
                    "spec",
                    new Span("shipping/01-overview.md", 10, 12))),
            List.of(
                new Edge(
                    new CanonicalId("billing#section:2.1"),
                    EdgeKind.MENTIONS,
                    new CanonicalId("billing#section:2"),
                    new Span("billing/01-overview.md", 17, 17),
                    "2",
                    "§2"),
                new Edge(
                    new CanonicalId("shipping#section:1"),
                    EdgeKind.MENTIONS,
                    new CanonicalId("billing#section:2"),
                    new Span("shipping/01-overview.md", 8, 8),
                    "2",
                    "Ledger §2")),
            List.of());

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(new FakeSpecTree(graph, Map.of()), List.of()))
        .extracting(Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                List.of("billing/01-overview.md", "billing#section:2"),
                "write the 1 mentions of `§2` in `billing/01-overview.md` as `billing §2`:"
                    + " `shipping/01-overview.md` declares `§2` too"));
  }

  @Test
  void shortIdOnlyOneScopeDeclaresIsNotAdvisedToBeQualified() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 5)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .written("decisions/d1.md", 2, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7");

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }
}
