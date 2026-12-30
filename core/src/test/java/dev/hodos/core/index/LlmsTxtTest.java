package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LlmsTxtTest {

  @Test
  void threeRequirementsGiveThreeLinkLinesOfTitlePathWithAnchorAndSummary() {
    Index index =
        new TestIndexBuilder()
            .requirement(
                "specs/check/spec.md", "Links reach files", 3, "check: A link SHALL reach a file.")
            .requirement(
                "specs/check/spec.md",
                "Anchors reach headings",
                9,
                "check: An anchor SHALL reach a heading.")
            .requirement(
                "specs/check/spec.md", "Gates read trees", 15, "check: A gate SHALL read its tree.")
            .scenario("check#requirement:gates-read-trees/pure", 17)
            .build();

    String exported = LlmsTxt.render(index);

    assertThat(exported)
        .isEqualTo(
            """
            # Specifications

            > 3 requirements, each its title, its source with its anchor and its summary.

            ## Requirements

            - [Anchors reach headings](specs/check/spec.md#requirement-anchors-reach-headings): \
            check: An anchor SHALL reach a heading.
            - [Gates read trees](specs/check/spec.md#requirement-gates-read-trees): \
            check: A gate SHALL read its tree.
            - [Links reach files](specs/check/spec.md#requirement-links-reach-files): \
            check: A link SHALL reach a file.
            """);
  }
}
