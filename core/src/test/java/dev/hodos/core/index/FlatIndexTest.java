package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FlatIndexTest {

  @Test
  void threeRequirementsGiveThreeLinesOfIdAndSummary() {
    Index index =
        new TestIndexBuilder()
            .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
            .requirement("Anchors reach headings", 9, "check: An anchor SHALL reach a heading.")
            .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
            .scenario("check#requirement:gates-read-trees/pure", 17)
            .build();

    String flat = new FlatIndex(8000).render(index);

    assertThat(flat.lines())
        .containsExactly(
            "check#requirement:anchors-reach-headings An anchor SHALL reach a heading.",
            "check#requirement:gates-read-trees A gate SHALL read its tree.",
            "check#requirement:links-reach-files A link SHALL reach a file.");
  }

  @Test
  void addedRequirementAddsOnlyItsLine() {
    FlatIndex flat = new FlatIndex(8000);
    TestIndexBuilder tree =
        new TestIndexBuilder()
            .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
            .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.");
    String before = flat.render(tree.build());

    String after =
        flat.render(
            tree.requirement("Baselines freeze", 21, "check: A baseline SHALL freeze.").build());

    assertThat(after.lines())
        .containsExactly(
            "check#requirement:baselines-freeze A baseline SHALL freeze.",
            before.lines().toList().get(0),
            before.lines().toList().get(1));
  }

  @Test
  void idsAlonePastTheCapNameTheirMeasuredSizeAndTheCap() {
    FlatIndex flat = new FlatIndex(5);

    String rendered =
        flat.render(
            new TestIndexBuilder()
                .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
                .build());

    assertThat(rendered).isEqualTo("check#requirement:links-reach-files\n");
    assertThat(flat.over(rendered)).contains("the flat index holds 9 tokens, over its cap of 5");
    assertThat(new FlatIndex(9).over(rendered)).isEmpty();
  }

  @Test
  void requirementAddedToFullIndexCutsOnlySummariesPastOneLength() {
    FlatIndex flat = new FlatIndex(56);
    TestIndexBuilder tree =
        new TestIndexBuilder()
            .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
            .requirement(
                "Links reach files",
                3,
                "check: A link SHALL reach a file that the tree holds or the site serves.");

    String rendered =
        flat.render(
            tree.requirement(
                    "Anchors reach headings",
                    9,
                    "check: An anchor SHALL reach a heading in the page the link names.")
                .build());

    assertThat(rendered.lines())
        .containsExactly(
            "check#requirement:anchors-reach-headings An anchor SHALL reach a heading in the",
            "check#requirement:gates-read-trees A gate SHALL read its tree.",
            "check#requirement:links-reach-files A link SHALL reach a file that the tree");
    assertThat(flat.over(rendered)).isEmpty();
  }
}
