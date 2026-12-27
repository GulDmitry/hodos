package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.page.Capped;
import dev.hodos.core.page.Continuation;
import dev.hodos.core.page.Tokens;
import java.util.List;
import org.junit.jupiter.api.Nested;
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
  void twoStoresGiveTwoFlatIndexesEachUnderItsCap() {
    Index index =
        new TestIndexBuilder()
            .requirement(
                "business/ordering/cart/spec.md",
                "Carts hold items",
                3,
                "check: A cart SHALL hold items.")
            .requirement(
                "infrastructure/shop/api/spec.md",
                "Api serves carts",
                3,
                "check: An api SHALL serve carts.")
            .build();
    FlatIndex flat = new FlatIndex(40);

    assertThat(flat.stores(index).keySet())
        .containsExactly("business/ordering", "infrastructure/shop");
    assertThat(flat.stores(index).values())
        .allSatisfy(each -> assertThat(Tokens.of(each)).isLessThanOrEqualTo(40));
    assertThat(flat.renderAll(index).lines())
        .containsExactly(
            "# business/ordering",
            "check#requirement:carts-hold-items A cart SHALL hold items.",
            "# infrastructure/shop",
            "check#requirement:api-serves-carts An api SHALL serve carts.");
  }

  @Test
  void treeWithOneIndexAnswersAsBefore() {
    Index index =
        new TestIndexBuilder()
            .requirement(
                "business/ordering/cart/spec.md",
                "Carts hold items",
                3,
                "check: A cart SHALL hold items.")
            .build();
    FlatIndex flat = new FlatIndex(8000);

    assertThat(flat.stores(index)).isEmpty();
    assertThat(flat.renderAll(index)).isEqualTo(flat.render(index));
  }

  @Test
  void flatIndexKeepsTheCapItWasMadeWith() {
    assertThat(new FlatIndex(40).cap()).isEqualTo(40);
  }

  @Nested
  class Shapes {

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

  @Nested
  class Caps {

    @Test
    void idsAlonePastTheCapNameTheirMeasuredSizeAndTheCap() {
      FlatIndex flat = new FlatIndex(5);

      String rendered =
          flat.render(
              new TestIndexBuilder()
                  .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
                  .build());

      assertThat(rendered).isEqualTo("check#requirement:links-reach-files\n");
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
      assertThat(Tokens.of(rendered)).isLessThanOrEqualTo(56);
    }

    @Test
    void summaryThatFillsTheBudgetExactlyIsKeptWhole() {
      Index index =
          new TestIndexBuilder()
              .requirement("Gates read trees", 15, "check: A gate SHALL read its trees.")
              .build();

      assertThat(new FlatIndex(16).render(index))
          .isEqualTo("check#requirement:gates-read-trees A gate SHALL read its trees.\n");
    }

    @Test
    void whenTheIndexFitsItsCapThenItsBytesAreThoseOfTheWholeRender() {
      Index index =
          new TestIndexBuilder()
              .requirement("Links reach files", 3, "check: A link SHALL reach a file.")
              .requirement("Gates read trees", 15, "check: A gate SHALL read its tree.")
              .build();

      String paged =
          new Capped(100_000)
              .part(
                  new FlatIndex(8000).requirements(index, ""),
                  new Continuation("index", List.of(), 0, "ab"));

      assertThat(paged)
          .isEqualTo(
              """
              check#requirement:gates-read-trees A gate SHALL read its tree.
              check#requirement:links-reach-files A link SHALL reach a file.
              """)
          .isEqualTo(new FlatIndex(8000).render(index));
    }
  }
}
