package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LinksGateTest {

  private final LinksGate gate = new LinksGate(new SiteRoutes(Optional.empty(), List.of()));

  @ParameterizedTest
  @ValueSource(
      strings = {
        "specs/README.md",
        "specs/README.md#the-index",
        "specs/check/spec.md#purpose",
        "src/Main.java#L10",
        "../README.md",
        "specs/check/scenarios/"
      })
  void aLinkThatReachesItsFileAndHeadingPasses(String to) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("specs/README.md", "the-index")
                .document("specs/check/spec.md", "purpose")
                .node("src/Main.java", NodeKind.CODE_SYMBOL)
                .link("specs/check/spec.md", 7, "written", to)
                .build(),
            Set.of("src/Main.java", "../README.md", "specs/check/scenarios/"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aLinkToMissingFileIsReportedWithItsLine() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("docs/README.md")
                .link("docs/README.md", 7, "rules/style.md", "docs/rules/style.md")
                .build(),
            Set.of("rules/style.md"));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding("links", "docs/README.md", 7, "link `rules/style.md` reaches no file"));
  }

  @Test
  void aLinkToMissingHeadingIsReportedNamingTheDocumentItMisses() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("docs/rules/style.md", "comments")
                .document("docs/README.md")
                .link(
                    "docs/README.md", 7, "rules/style.md#Comments", "docs/rules/style.md#Comments")
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "links",
                "docs/README.md",
                7,
                "link `rules/style.md#Comments` reaches no heading `Comments` in"
                    + " docs/rules/style.md"));
  }

  @Test
  void aLinkToMissingHeadingOfItsOwnDocumentIsReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("README.md", "usage")
                .link("README.md", 7, "#install", "README.md#install")
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .extracting(Finding::message)
        .containsExactly("link `#install` reaches no heading `install` in README.md");
  }

  @Test
  void aLinkNoReaderCanFollowIsReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("README.md")
                .unfollowable("README.md", 7, "read me.md")
                .build(),
            Set.of("read me.md"));

    assertThat(gate.run(tree).findings())
        .extracting(Finding::message)
        .containsExactly("link `read me.md` is not a link a reader can follow");
  }

  @Test
  void everyBrokenLinkOfEveryDocumentIsReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md")
                .document("b.md")
                .link("a.md", 1, "x.md", "x.md")
                .link("a.md", 2, "b.md", "b.md")
                .link("b.md", 5, "y.md", "y.md")
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .extracting(Finding::path, Finding::line)
        .containsExactly(tuple("a.md", 1), tuple("b.md", 5));
  }

  @Test
  void findingsAreListedByPageThenLineWhateverTheirTarget() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md")
                .document("b.md")
                .link("b.md", 2, "a.md#gone", "a.md#gone")
                .link("a.md", 4, "a.md#gone", "a.md#gone")
                .unfollowable("a.md", 3, "a b.md")
                .link("a.md", 1, "z.md", "z.md")
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .extracting(Finding::path, Finding::line)
        .containsExactly(tuple("a.md", 1), tuple("a.md", 3), tuple("a.md", 4), tuple("b.md", 2));
  }

  @Test
  void aMentionOfMissingFileIsNoLinkAndIsNotReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md").mention("README.md", 3, "gone.md").build(),
            Set.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void aDiagnosticOfAnotherKindIsNoLinkFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("README.md", "usage", "usage").build(), Set.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedLinks() {
    assertThat(gate.id()).isEqualTo("links");
  }
}
