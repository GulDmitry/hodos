package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class ShortlistTest {

  @Test
  void taskWordOfOneTitleWithOneKeptGivesThatRequirementsLine() {
    Index index =
        new TestIndexBuilder()
            .linkAndGateRequirements()
            .node(
                "check#requirement:links-reach-files",
                NodeKind.REQUIREMENT,
                "Links reach files",
                "")
            .node(
                "check#requirement:gates-read-trees", NodeKind.REQUIREMENT, "Gates read trees", "")
            .build();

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
    Index index =
        new TestIndexBuilder()
            .linkAndGateRequirements()
            .node(
                "check#requirement:links-reach-files",
                NodeKind.REQUIREMENT,
                "Links reach files",
                "")
            .node(
                "check#requirement:gates-read-trees", NodeKind.REQUIREMENT, "Gates read trees", "")
            .build();

    assertThat(new Shortlist(index, new FlatIndex(8000)).top("zebra", 5)).isEmpty();
  }

  @Test
  void rankedIdsOfTheCeilingAreTheIdsOfTheShortlistAtK() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:links-reach-files", NodeKind.REQUIREMENT, "Shared", "")
            .node("check#requirement:gates-read-trees", NodeKind.REQUIREMENT, "Shared", "")
            .build();
    Shortlist shortlist = new Shortlist(index, new FlatIndex(8000));

    assertThat(shortlist.rankedIds("shared"))
        .containsExactly(
            "check#requirement:gates-read-trees", "check#requirement:links-reach-files");
    assertThat(shortlist.top("shared", 1).lines())
        .singleElement()
        .asString()
        .startsWith(shortlist.rankedIds("shared").getFirst());
  }

  @Test
  void capabilityMatchingTheTaskBetterTakesNoPlaceInTheShortlist() {
    Index index =
        new TestIndexBuilder()
            .node("check#capability:check", NodeKind.CAPABILITY, "Shared shared", "shared")
            .node("check#requirement:gates-read-trees", NodeKind.REQUIREMENT, "Shared", "")
            .build();

    assertThat(new Shortlist(index, new FlatIndex(8000)).rankedIds("shared"))
        .containsExactly("check#requirement:gates-read-trees");
  }
}
