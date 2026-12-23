package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.model.Document;
import dev.hodos.core.model.Finding;
import dev.hodos.core.model.Link;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LinksGateTest {

  private final LinksGate gate = new LinksGate();

  @ParameterizedTest
  @ValueSource(
      strings = {
        "../README.md",
        "../README.md#the-index",
        "../README.md#",
        "#purpose",
        "/specs/README.md",
        "../../src/Main.java#L10",
        "../../../README.md",
        "read%20me.md",
        "scenarios/"
      })
  void aLinkThatReachesItsFileAndHeadingPasses(String destination) {
    FakeSpecTree tree =
        new FakeSpecTree(
            List.of(
                new Document("specs/README.md", Set.of("the-index"), List.of()),
                new Document(
                    "specs/check/spec.md", Set.of("purpose"), List.of(new Link(destination, 7)))),
            Set.of(
                "src/Main.java",
                "../README.md",
                "specs/check/read me.md",
                "specs/check/scenarios/"));

    assertThat(gate.findings(tree)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"https://example.com/missing.md", "mailto:someone@example.com", "//example.com/a"})
  void aLinkOutOfTheRepositoryIsNotFollowed(String destination) {
    FakeSpecTree tree =
        new FakeSpecTree(
            List.of(new Document("README.md", Set.of(), List.of(new Link(destination, 7)))),
            Set.of());

    assertThat(gate.findings(tree)).isEmpty();
  }

  @Test
  void aLinkToMissingFileIsReportedWithItsLine() {
    FakeSpecTree tree =
        new FakeSpecTree(
            List.of(
                new Document("docs/README.md", Set.of(), List.of(new Link("rules/style.md", 7)))),
            Set.of("rules/style.md"));

    assertThat(gate.findings(tree))
        .containsExactly(
            new Finding("links", "docs/README.md", 7, "link `rules/style.md` reaches no file"));
  }

  @Test
  void aLinkToMissingHeadingIsReportedNamingTheDocumentItMisses() {
    FakeSpecTree tree =
        new FakeSpecTree(
            List.of(
                new Document("docs/rules/style.md", Set.of("comments"), List.of()),
                new Document(
                    "docs/README.md", Set.of(), List.of(new Link("rules/style.md#Comments", 7)))),
            Set.of());

    assertThat(gate.findings(tree))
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
            List.of(new Document("README.md", Set.of("usage"), List.of(new Link("#install", 7)))),
            Set.of());

    assertThat(gate.findings(tree))
        .extracting(Finding::message)
        .containsExactly("link `#install` reaches no heading `install` in README.md");
  }

  @Test
  void aLinkNoReaderCanFollowIsReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            List.of(new Document("README.md", Set.of(), List.of(new Link("read me.md", 7)))),
            Set.of("read me.md"));

    assertThat(gate.findings(tree))
        .extracting(Finding::message)
        .containsExactly("link `read me.md` is not a link a reader can follow");
  }

  @Test
  void everyBrokenLinkOfEveryDocumentIsReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            List.of(
                new Document("a.md", Set.of(), List.of(new Link("x.md", 1), new Link("b.md", 2))),
                new Document("b.md", Set.of(), List.of(new Link("y.md", 5)))),
            Set.of());

    assertThat(gate.findings(tree))
        .extracting(Finding::path, Finding::line)
        .containsExactly(tuple("a.md", 1), tuple("b.md", 5));
  }

  @Test
  void theGateIsNamedLinks() {
    assertThat(gate.id()).isEqualTo("links");
  }
}
