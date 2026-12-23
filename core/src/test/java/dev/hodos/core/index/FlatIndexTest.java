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
            "check#requirement:anchors-reach-headings check: An anchor SHALL reach a heading.",
            "check#requirement:gates-read-trees check: A gate SHALL read its tree.",
            "check#requirement:links-reach-files check: A link SHALL reach a file.");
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
            "check#requirement:baselines-freeze check: A baseline SHALL freeze.",
            before.lines().toList().get(0),
            before.lines().toList().get(1));
  }

  @Test
  void flatIndexPastItsCapNamesMeasuredSizeAndCap() {
    FlatIndex flat = new FlatIndex(10);

    String rendered =
        flat.render(
            new TestIndexBuilder()
                .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
                .build());

    assertThat(flat.over(rendered)).contains("the flat index holds 18 tokens, over its cap of 10");
    assertThat(new FlatIndex(18).over(rendered)).isEmpty();
  }
}
