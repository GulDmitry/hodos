package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReachableGateTest {

  private final ReachableGate gate =
      new ReachableGate(
          List.of("AGENTS.md"),
          new SiteRoutes(Optional.empty(), List.of("https://example.com/acme/blob/main")));

  @Test
  void documentLinkedFromNoReachableDocumentOrOnlyByRouteEndingTwoPathsOrMissingLinkIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("AGENTS.md")
                .document("blog/notes.md")
                .document("docs/notes.md")
                .document("docs/old.md")
                .node("src/Main.src", NodeKind.CODE_SYMBOL)
                .link("docs/old.md", 3, "notes.md", "docs/notes.md")
                .link("AGENTS.md", 4, "/notes", "notes")
                .link("AGENTS.md", 6, "gone.md", "gone.md")
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "reachable",
                "blog/notes.md",
                1,
                "document `blog/notes.md` is linked from no document a root reaches"),
            new Finding(
                "reachable",
                "docs/notes.md",
                1,
                "document `docs/notes.md` is linked from no document a root reaches"),
            new Finding(
                "reachable",
                "docs/old.md",
                1,
                "document `docs/old.md` is linked from no document a root reaches"));
  }

  @Test
  void pageReachedThroughAnotherByLinkPathInCodeOwnUrlOrFolderGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("AGENTS.md")
                .document("docs/README.md")
                .document("docs/rules/style.md", "names")
                .document("docs/notes.md")
                .document("install.md")
                .document("guides/start.md")
                .document("guides/deep/more.md")
                .link("AGENTS.md", 5, "docs/README.md", "docs/README.md")
                .link("AGENTS.md", 6, "guides/", "guides/")
                .link("docs/README.md", 2, "rules/style.md#names", "docs/rules/style.md#names")
                .build(),
            Set.of("guides"),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(
                "docs/README.md",
                new TestDocumentBuilder("docs/README.md")
                    .passage(3, "Notes: `notes.md`.")
                    .passage(
                        4, "See [install](https://example.com/acme/blob/main/install.md#steps).")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"docs/", "docs"})
  void linkToFolderReachesItsReadme(String to) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("AGENTS.md")
                .document("docs/README.md")
                .link("AGENTS.md", 5, to, to)
                .build(),
            Set.of("docs"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void mentionOfRequirementReachesTheDocumentDeclaringIt() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("AGENTS.md")
                .document("parts/03-rules.md")
                .node(
                    new CanonicalId("parts#R12"),
                    NodeKind.REQUIREMENT,
                    new Span("parts/03-rules.md", 7, 7))
                .mention("AGENTS.md", 4, "parts#R12")
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .extracting("findings", "notices")
        .containsExactly(List.of(), List.of());
  }

  @Test
  void unresolvedMentionReachesNoDocument() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("AGENTS.md")
                .document("README.md")
                .edge(
                    new Edge(
                        new CanonicalId("AGENTS.md"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#code:LinksGate"),
                        new Span("AGENTS.md", 2, 2),
                        "LinksGate",
                        "LinksGate",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "reachable",
                "README.md",
                1,
                "document `README.md` is linked from no document a root reaches"));
  }

  @Test
  void requirementOfUnreachedDocumentIsNamedAtItsLine() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("AGENTS.md")
                .document("parts/03-rules.md")
                .node(
                    new CanonicalId("parts/03-rules.md#R12"),
                    NodeKind.REQUIREMENT,
                    new Span("parts/03-rules.md", 7, 7))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .extracting(Finding::line, Finding::message)
        .containsExactly(
            tuple(1, "document `parts/03-rules.md` is linked from no document a root reaches"),
            tuple(
                7,
                "requirement `parts/03-rules.md#R12` is linked or mentioned from no document a root"
                    + " reaches"));
  }

  @Test
  void profileWithoutRequirementsGivesOneNoticeAndChecksDocumentsAlone() {
    FakeSpecTree tree =
        new FakeSpecTree(new TestGraphBuilder().document("AGENTS.md").build(), Set.of());

    assertThat(gate.run(tree).notices())
        .containsExactly(
            "the profile gives no requirements, so only documents were checked for reach");
  }

  @Test
  void rootThatIsNoDocumentGivesOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).notices())
        .containsExactly("root `AGENTS.md` matches no document of the tree");
  }

  @Test
  void everyDocumentRootGlobMatchesIsReached() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("specs/links/spec.md").document("specs/a.md").build(),
            Set.of());

    assertThat(
            new ReachableGate(
                    List.of("specs/*/spec.md"), new SiteRoutes(Optional.empty(), List.of()))
                .run(tree)
                .findings())
        .extracting(Finding::path)
        .containsExactly("specs/a.md");
  }

  @Test
  void theGateIsNamedReachable() {
    assertThat(gate.id()).isEqualTo("reachable");
  }
}
