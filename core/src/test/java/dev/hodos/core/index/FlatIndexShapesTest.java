package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FlatIndexShapesTest {

  @Test
  void idsShapeGivesOneLineOfIdAlonePerRequirement() {
    Index index =
        new TestIndexBuilder()
            .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
            .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
            .requirement("Anchors reach headings", 9, "check: An anchor SHALL reach a heading.")
            .build();

    assertThat(new FlatIndex(8000, IndexShape.IDS).render(index).lines())
        .containsExactly(
            "check#requirement:anchors-reach-headings",
            "check#requirement:gates-read-trees",
            "check#requirement:links-reach-files");
  }

  @Test
  void groupedShapeWritesTheIdPrefixOnceAndStartsEachLineWithTheSlugThatCompletesIt() {
    Index index =
        new TestIndexBuilder()
            .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
            .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
            .build();

    assertThat(new FlatIndex(8000, IndexShape.GROUPED).render(index).lines())
        .containsExactly(
            "## check#requirement:",
            "gates-read-trees A gate SHALL read its tree.",
            "links-reach-files A link SHALL reach a file.");
  }

  @Test
  void termsShapeDropsSummaryWordsThatRepeatTheIdAndKeepsCodeSpansWhole() {
    Index index =
        new TestIndexBuilder()
            .requirement(
                "Links reach files", 3, "check: A link SHALL reach files in `docs/a b.md` today.")
            .build();

    assertThat(new FlatIndex(8000, IndexShape.TERMS).render(index).lines())
        .containsExactly(
            "check#requirement:links-reach-files A link SHALL in `docs/a b.md` today.");
  }

  @Test
  void capabilityPrefixShapeStartsEachSummaryWithItsCapabilityAndOneColon() {
    Index index =
        new TestIndexBuilder()
            .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
            .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
            .build();

    assertThat(new FlatIndex(8000, IndexShape.CAPABILITY_PREFIX).render(index).lines())
        .containsExactly(
            "check#requirement:gates-read-trees check: A gate SHALL read its tree.",
            "check#requirement:links-reach-files check: A link SHALL reach a file.");
  }

  @Test
  void shapedIndexBuiltTwiceIsEqualByteForByte() {
    for (IndexShape shape : IndexShape.values()) {
      FlatIndex flat = new FlatIndex(8000, shape);

      assertThat(
              flat.render(
                  new TestIndexBuilder()
                      .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
                      .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
                      .build()))
          .isEqualTo(
              flat.render(
                  new TestIndexBuilder()
                      .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
                      .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
                      .build()));
    }
  }

  @Test
  void groupedShapeSpendsItsHeadingsFromTheBudgetOfTheSummaries() {
    Index index =
        new TestIndexBuilder()
            .requirement("Gates read trees", 15, "check: A gate SHALL read its trees.")
            .build();

    assertThat(new FlatIndex(13, IndexShape.GROUPED).render(index))
        .isEqualTo("## check#requirement:\ngates-read-trees A gate SHALL\n");
  }
}
