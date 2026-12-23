package dev.hodos.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.model.Document;
import dev.hodos.core.model.Link;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MarkdownReaderTest {

  private final MarkdownReader reader = new MarkdownReader();

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "# Purpose | purpose",
        "## Where a new thing goes | where-a-new-thing-goes",
        "### Requirement: A link reaches a file | requirement-a-link-reaches-a-file",
        "## The `check` command | the-check-command",
        "## What's built, and what isn't? | whats-built-and-what-isnt",
        "## snake_case and kebab-case | snake_case-and-kebab-case",
        "## Größe *und* Maß | größe-und-maß",
        "## See [the index](README.md) | see-the-index"
      })
  void aHeadingGetsTheAnchorItsCodeHostGivesIt(String heading, String anchor) {
    Document document = reader.read("spec.md", heading);

    assertThat(document.anchors()).containsExactly(anchor);
  }

  @Test
  void aRepeatedHeadingIsNumberedFromItsSecondUse() {
    Document document =
        reader.read(
            "spec.md",
            """
            ## Scenario
            ## Scenario
            ## Scenario
            ## Scenario 1
            """);

    assertThat(document.anchors())
        .containsExactlyInAnyOrder("scenario", "scenario-1", "scenario-2", "scenario-1-1");
  }

  @Test
  void everyLinkAndImageIsReadWithTheLineItStandsOn() {
    Document document =
        reader.read(
            "README.md",
            """
            # hodos

            Read [the index](openspec/specs/README.md) and [why](docs/decisions/README.md#index).

            ![rings](docs/rings.svg)

            ## See [the rules][rules]

            [rules]: AGENTS.md
            """);

    assertThat(document.links())
        .containsExactly(
            new Link("openspec/specs/README.md", 3),
            new Link("docs/decisions/README.md#index", 3),
            new Link("docs/rings.svg", 5),
            new Link("AGENTS.md", 7));
  }

  @Test
  void anImageInsideLinkIsReadBesideTheLink() {
    Document document = reader.read("README.md", "[![build](docs/badge.svg)](docs/ci.md)\n");

    assertThat(document.links())
        .containsExactly(new Link("docs/ci.md", 1), new Link("docs/badge.svg", 1));
  }

  @Test
  void aLinkWrittenAsCodeIsNotLink() {
    Document document =
        reader.read(
            "README.md",
            """
            Write `[text](missing.md)` for a link.

            ```
            [text](missing.md)
            ```
            """);

    assertThat(document.links()).isEmpty();
  }

  @Test
  void aDocumentIsReadUnderThePathItWasGiven() {
    assertThat(reader.read("docs/rules/style.md", "").path()).isEqualTo("docs/rules/style.md");
  }
}
