package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CapabilityLinesTest {

  @Test
  void twoCapabilitiesGiveTwoLinesOfNameAndPurpose() {
    Index index =
        new TestIndexBuilder()
            .capabilities(2, "purpose")
            .requirement(
                "specs/check/spec.md", "Links reach files", 3, "c1: A link SHALL reach a file.")
            .build();

    assertThat(new CapabilityLines(index, new FlatIndex(8000)).all().lines())
        .containsExactly("c1 purpose", "c2 purpose");
  }

  @Test
  void askedCapabilityGivesItsRequirementsLinesAndNoOthers() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "")
            .capability("graph", "specs/graph/spec.md", "")
            .requirement(
                "specs/check/spec.md", "Links reach files", 3, "check: A link SHALL reach a file.")
            .build();

    assertThat(new CapabilityLines(index, new FlatIndex(8000)).of("graph").text()).isEmpty();
    assertThat(new CapabilityLines(index, new FlatIndex(8000)).of("check").text())
        .isEqualTo("check#requirement:links-reach-files A link SHALL reach a file.\n");
  }

  @Test
  void unknownCapabilityIsRefusedByName() {
    Index index =
        new TestIndexBuilder()
            .capabilities(2, "purpose")
            .requirement(
                "specs/check/spec.md", "Links reach files", 3, "c1: A link SHALL reach a file.")
            .build();

    assertThat(new CapabilityLines(index, new FlatIndex(8000)).of("zebra").refusal())
        .contains("no capability is named `zebra`");
  }

  @Test
  void aCapabilityAsTheCompilerWritesItIsNamedByItsFolderAndAskedForByThatName() {
    Index index =
        new TestCompiledCapabilityBuilder(
                new TestIndexBuilder()
                    .requirement(
                        "specs/check/spec.md",
                        "Links reach files",
                        3,
                        "check: A link SHALL reach a file."))
            .compiledCapability("check", "Holds the gates.")
            .build();
    CapabilityLines lines = new CapabilityLines(index, new FlatIndex(8000));

    assertThat(lines.all()).isEqualTo("check Holds the gates.\n");
    assertThat(lines.of("check").refusal()).isEmpty();
  }

  @Test
  void requirementOfFolderWithoutCapabilityDoesNotMakeThatFolderAskable() {
    Index index =
        new TestIndexBuilder()
            .requirement(
                "specs/check/spec.md", "Links reach files", 3, "check: A link SHALL reach a file.")
            .build();

    assertThat(new CapabilityLines(index, new FlatIndex(8000)).of("check").refusal())
        .contains("no capability is named `check`");
  }
}
