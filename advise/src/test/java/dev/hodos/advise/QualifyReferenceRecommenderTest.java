package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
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

  @Test
  void bareSectionOfFolderDeclaringAnAliasIsAdvisedTheAliasForm() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 5)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .node("shipping/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .written("decisions/d1.md", 2, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7");
    CanonicalId owner = new CanonicalId("billing/spec.md#§7");

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(
                    new FakeSpecTree(
                        graph.build(), Map.of(), new TreeMap<>(Map.of(owner.scope(), "Ledger"))),
                    List.of()))
        .extracting(Recommendation::change)
        .containsExactly(
            "write the 1 mentions of `§7` in `decisions/d1.md` as `Ledger §7`:"
                + " `shipping/spec.md` declares `§7` too");
  }

  @Test
  void ambiguousSectionMentionIsAdvisedOneQualifiedFormPerCandidate() {
    Span billing = new Span("billing/01-overview.md", 11, 17);
    Span shipping = new Span("shipping/01-overview.md", 10, 12);
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("0-billing/01-overview.md"),
                    NodeKind.DOCUMENT,
                    "spec",
                    new Span("billing/01-overview.md", 1, 30)),
                new Node(new CanonicalId("billing#section:2"), NodeKind.SECTION, "spec", billing),
                new Node(
                    new CanonicalId("shipping#section:2"), NodeKind.SECTION, "spec", shipping)),
            IntStream.of(4, 9)
                .mapToObj(line ->
                    new Edge(
                        new CanonicalId("#term:fee"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#section:2"),
                        new Span("glossary.md", line, line),
                        "2",
                        "§2",
                        false,
                        new TreeMap<>()))
                .toList(),
            IntStream.of(4, 9)
                .mapToObj(line ->
                    new Diagnostic(
                        "ambiguous-reference",
                        "2",
                        List.of(new Span("glossary.md", line, line), billing, shipping)))
                .toList());

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(
                    new FakeSpecTree(graph, Map.of(), new TreeMap<>(Map.of("billing", "Ledger"))),
                    List.of()))
        .extracting(Recommendation::kind, Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                "qualify-reference",
                List.of("glossary.md", "#section:2"),
                "write each of the 2 mentions of `§2` in `glossary.md` as the one it means:"
                    + " `Ledger §2` for `billing/01-overview.md`,"
                    + " `shipping §2` for `shipping/01-overview.md`"));
  }

  @Test
  void mentionsOfOneSharedIdInTwoFilesAreAdvisedOneRecommendationPerFile() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("decisions/d1.md", 5)
            .document("decisions/d2.md", 5)
            .node("billing/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .node("shipping/spec.md", "§7", NodeKind.SECTION, 2, 3)
            .written("decisions/d1.md", 2, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7")
            .written("decisions/d2.md", 2, EdgeKind.MENTIONS, "billing/spec.md#§7", "§7");

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::targets)
        .containsExactly(
            List.of("decisions/d1.md", "billing/spec.md#§7"),
            List.of("decisions/d2.md", "billing/spec.md#§7"));
  }

  @Test
  void ambiguityDiagnosticsOfAnotherCodeOrOfOneResolvedOrQualifiedMentionAreAdvisedNothing() {
    Span billing = new Span("billing/01-overview.md", 11, 17);
    Span shipping = new Span("shipping/01-overview.md", 10, 12);
    Graph graph =
        new Graph(
            List.of(
                new Node(new CanonicalId("billing#section:2"), NodeKind.SECTION, "spec", billing),
                new Node(
                    new CanonicalId("shipping#section:2"), NodeKind.SECTION, "spec", shipping)),
            List.of(
                new Edge(
                    new CanonicalId("#term:fee"),
                    EdgeKind.MENTIONS,
                    new CanonicalId("#section:2"),
                    new Span("glossary.md", 4, 4),
                    "2",
                    "§2",
                    false,
                    new TreeMap<>()),
                new Edge(
                    new CanonicalId("#term:fee"),
                    EdgeKind.MENTIONS,
                    new CanonicalId("billing#section:2"),
                    new Span("glossary.md", 5, 5),
                    "2",
                    "Ledger §2",
                    true,
                    new TreeMap<>()),
                new Edge(
                    new CanonicalId("#term:fee"),
                    EdgeKind.MENTIONS,
                    new CanonicalId("#section:2"),
                    new Span("glossary.md", 6, 6),
                    "2",
                    "Ledger §2",
                    false,
                    new TreeMap<>())),
            List.of(
                new Diagnostic(
                    "unresolved-reference",
                    "2",
                    List.of(new Span("glossary.md", 4, 4), billing, shipping)),
                new Diagnostic(
                    "ambiguous-reference",
                    "2",
                    List.of(new Span("glossary.md", 5, 5), billing, shipping)),
                new Diagnostic(
                    "ambiguous-reference",
                    "2",
                    List.of(new Span("glossary.md", 6, 6), billing, shipping))));

    assertThat(
            new QualifyReferenceRecommender()
                .recommend(new FakeSpecTree(graph, Map.of()), List.of()))
        .isEmpty();
  }
}
