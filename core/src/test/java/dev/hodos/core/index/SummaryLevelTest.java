package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class SummaryLevelTest {

  private final Index index =
      new TestIndexBuilder()
          .requirement(
              "specs/check/spec.md", "Links reach files", 3, "check: A link SHALL reach a file.")
          .requirement(
              "specs/check/spec.md", "Gates read trees", 15, "check: A gate SHALL read its tree.")
          .build();

  @Test
  void whenTheCapAllowsOnlyPartOfTheSummariesThenTheLevelIsTheLongestThatFits() {
    assertThat(new SummaryLevel(23, IndexShape.FULL).of(index, "")).isEqualTo(9);
  }

  @Test
  void whenTheIndexIsReadFromPrefixThenTheSameLevelIsFoundByScanningItsLines() {
    assertThat(new SummaryLevel(23, IndexShape.FULL).of(index, "check#")).isEqualTo(9);
  }

  @Test
  void whenTheCapHoldsEverySummaryThenTheLevelIsTheLongestSummary() {
    assertThat(new SummaryLevel(8000, IndexShape.FULL).of(index, "")).isEqualTo(27);
  }

  @Test
  void whenTheShapeIsIdsThenNoSummaryIsKeptWhateverTheWholeIndexHolds() {
    assertThat(new SummaryLevel(23, IndexShape.IDS).of(index, "")).isZero();
  }

  @Test
  void whenManySummariesShareLengthThenEachOfThemCountsAgainstTheCap() {
    Index twins =
        new TestIndexBuilder()
            .requirement("specs/check/spec.md", "Aa", 3, "check: abcdefghij")
            .requirement("specs/check/spec.md", "Bb", 15, "check: abcdefghij")
            .build();

    assertThat(new SummaryLevel(15, IndexShape.FULL).of(twins, "")).isEqualTo(8);
  }

  @Test
  void whenLineSitsOutsideThePrefixThenItsIdDoesNotShrinkTheLevel() {
    Index mixed =
        new TestIndexBuilder()
            .requirement(
                "specs/check/spec.md", "Links reach files", 3, "check: A link SHALL reach a file.")
            .requirement(
                "specs/check/spec.md", "Gates read trees", 15, "check: A gate SHALL read its tree.")
            .node("nav#requirement:x", NodeKind.REQUIREMENT, "X", "body")
            .build();

    assertThat(new SummaryLevel(23, IndexShape.FULL).of(mixed, "check#")).isEqualTo(9);
  }
}
