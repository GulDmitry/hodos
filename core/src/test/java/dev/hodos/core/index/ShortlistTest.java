package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class ShortlistTest {

  private static TestIndexBuilder tree() {
    return new TestIndexBuilder()
        .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
        .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
        .node("check#requirement:links-reach-files", NodeKind.REQUIREMENT, "Links reach files", "")
        .node("check#requirement:gates-read-trees", NodeKind.REQUIREMENT, "Gates read trees", "");
  }

  @Test
  void taskWordOfOneTitleWithKOneGivesThatRequirementsLine() {
    Index index = tree().build();

    assertThat(new Shortlist(index, new FlatIndex(8000)).top("which links exist", 1))
        .isEqualTo("check#requirement:links-reach-files A link SHALL reach a file.\n");
  }

  @Test
  void equalScoresAreOrderedByCanonicalId() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:links-reach-files", NodeKind.REQUIREMENT, "Shared", "")
            .node("check#requirement:gates-read-trees", NodeKind.REQUIREMENT, "Shared", "")
            .build();

    assertThat(new Shortlist(index, new FlatIndex(8000)).top("shared", 2).lines())
        .containsExactly(
            "check#requirement:gates-read-trees", "check#requirement:links-reach-files");
  }

  @Test
  void taskWithNoWordOfAnyLineGivesAnEmptyShortlist() {
    Index index = tree().build();

    assertThat(new Shortlist(index, new FlatIndex(8000)).top("zebra", 5)).isEmpty();
  }
}
