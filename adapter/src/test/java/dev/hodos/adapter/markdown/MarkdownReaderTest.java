package dev.hodos.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MarkdownReaderTest {

  private final MarkdownReader reader = new MarkdownReader();

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "# Purpose | spec.md#purpose",
        "## Where a new thing goes | spec.md#where-a-new-thing-goes",
        "### Requirement: A link reaches a file | spec.md#requirement-a-link-reaches-a-file",
        "## The `check` command | spec.md#the-check-command",
        "## What's built, and what isn't? | spec.md#whats-built-and-what-isnt",
        "## snake_case and kebab-case | spec.md#snake_case-and-kebab-case",
        "## Größe *und* Maß | spec.md#größe-und-maß",
        "## See [the index](README.md) | spec.md#see-the-index"
      })
  void aHeadingGetsTheAnchorItsCodeHostGivesIt(String heading, String anchor) {
    Fragment fragment = reader.read("spec.md", heading);

    assertThat(fragment.nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("spec.md"), new CanonicalId(anchor));
  }

  @Test
  void aRepeatedHeadingIsNumberedFromItsSecondUse() {
    Fragment fragment =
        reader.read(
            "spec.md",
            """
            ## Scenario
            ## Scenario
            ## Scenario
            ## Scenario 1
            """);

    assertThat(fragment.nodes())
        .extracting(Node::id)
        .containsExactlyInAnyOrder(
            new CanonicalId("spec.md"),
            new CanonicalId("spec.md#scenario"),
            new CanonicalId("spec.md#scenario-1"),
            new CanonicalId("spec.md#scenario-2"),
            new CanonicalId("spec.md#scenario-1-1"));
  }

  @Test
  void aDocumentIsOneDocumentNodeAndEachHeadingOneSectionNode() {
    Fragment fragment =
        reader.read(
            "spec.md",
            """
            # Spec

            ## Purpose

            Holds the rules.
            """);

    assertThat(fragment.nodes())
        .contains(
            new Node(
                new CanonicalId("spec.md"), NodeKind.DOCUMENT, "spec", new Span("spec.md", 1, 5)),
            new Node(
                new CanonicalId("spec.md#purpose"),
                NodeKind.SECTION,
                "spec",
                new Span("spec.md", 3, 3)));
  }

  @Test
  void everyLinkAndImageIsReadWithTheLineItStandsOn() {
    Fragment fragment =
        reader.read(
            "README.md",
            """
            # hodos

            Read [the index](openspec/specs/README.md) and [why](docs/decisions/README.md#index).

            ![rings](docs/rings.svg)

            ## See [the rules][rules]

            [rules]: AGENTS.md
            """);

    assertThat(fragment.edges())
        .extracting(Edge::reference, edge -> edge.span().firstLine())
        .containsExactly(
            tuple("openspec/specs/README.md", 3),
            tuple("docs/decisions/README.md#index", 3),
            tuple("docs/rings.svg", 5),
            tuple("AGENTS.md", 7));
  }

  @Test
  void anImageInsideLinkIsReadBesideTheLink() {
    Fragment fragment = reader.read("README.md", "[![build](docs/badge.svg)](docs/ci.md)\n");

    assertThat(fragment.edges())
        .extracting(Edge::reference, Edge::text)
        .containsExactly(tuple("docs/ci.md", "build"), tuple("docs/badge.svg", "build"));
  }

  @Test
  void aLinkWrittenAsCodeIsNotLink() {
    Fragment fragment =
        reader.read(
            "README.md",
            """
            Write `[text](missing.md)` for a link.

            ```
            [text](missing.md)
            ```
            """);

    assertThat(fragment.edges()).isEmpty();
  }

  @Test
  void aDocumentIsReadUnderThePathItWasGiven() {
    assertThat(reader.read("docs/rules/style.md", "").nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("docs/rules/style.md"));
  }

  @Test
  void aDocumentLinkingAnotherGivesOneLinksEdgeWithItsSpanAndItsLinkText() {
    Fragment fragment =
        reader.read(
            "docs/README.md",
            """
            # Docs

            Read [the `style` rules](rules/style.md#comments).
            """);

    assertThat(fragment.edges())
        .containsExactly(
            new Edge(
                new CanonicalId("docs/README.md"),
                EdgeKind.LINKS,
                new CanonicalId("docs/rules/style.md#comments"),
                new Span("docs/README.md", 3, 3),
                "rules/style.md#comments",
                "the style rules"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "https://example.com/missing.md",
        "mailto:someone@example.com",
        "//example.com/a",
        "https://example.com/blob/[version_template]/README.md"
      })
  void aDestinationWithSchemeOrHostGivesNoEdge(String destination) {
    Fragment fragment = reader.read("README.md", "[out](" + destination + ")\n");

    assertThat(fragment.edges()).isEmpty();
    assertThat(fragment.diagnostics()).isEmpty();
  }

  @Test
  void aDestinationNoReaderCanFollowIsOneDiagnosticWithItsSpan() {
    Fragment fragment = reader.read("README.md", "# Home\n\n[read](<read me.md>)\n");

    assertThat(fragment.edges()).isEmpty();
    assertThat(fragment.diagnostics())
        .containsExactly(
            new Diagnostic(
                "unfollowable-link", "read me.md", List.of(new Span("README.md", 3, 3))));
  }

  @Nested
  class AnExplicitHtmlAnchor {

    @Test
    void anElementWithAnIdIsAnAnchorOfItsPageOnTheLineItStandsOn() {
      Fragment fragment =
          reader.read(
              "guide.md",
              """
              # Guide

              Run it. <a id="install"></a>

              <div id="usage">
              Use it.
              </div>
              """);

      assertThat(fragment.nodes())
          .contains(
              new Node(
                  new CanonicalId("guide.md#install"),
                  NodeKind.SECTION,
                  "spec",
                  new Span("guide.md", 3, 3)),
              new Node(
                  new CanonicalId("guide.md#usage"),
                  NodeKind.SECTION,
                  "spec",
                  new Span("guide.md", 5, 5)));
    }

    @ParameterizedTest
    @ValueSource(
        strings = {
          "```\n<a id=\"install\"></a>\n```\n",
          "Text.\n\n    <a id=\"install\"></a>\n",
          "Write `<a id=\"install\"></a>` for an anchor.\n"
        })
    void anIdWrittenAsCodeIsNoAnchor(String text) {
      Fragment fragment = reader.read("guide.md", text);

      assertThat(fragment.nodes())
          .extracting(Node::id)
          .containsExactly(new CanonicalId("guide.md"));
    }

    @Test
    void anExplicitAnchorLeavesTheNumberingOfRepeatedHeadingsAlone() {
      Fragment fragment =
          reader.read(
              "spec.md",
              """
              <a id="scenario-1"></a>

              ## Scenario
              ## Scenario
              """);

      assertThat(fragment.nodes())
          .extracting(Node::id, node -> node.span().firstLine())
          .containsExactly(
              tuple(new CanonicalId("spec.md"), 1),
              tuple(new CanonicalId("spec.md#scenario-1"), 1),
              tuple(new CanonicalId("spec.md#scenario"), 3),
              tuple(new CanonicalId("spec.md#scenario-1"), 4));
    }
  }
}
