package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SummariesTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "Links resolve or fail. | check#requirement:links Links resolve.",
        "Links resolve. | check#requirement:links A link resolves."
      })
  void generatedSummaryIsServedOnlyWhileItsRequirementIsUnchanged(String text, String line) {
    Index index =
        new TestIndexBuilder()
            .requirement("specs/check/spec.md", "Links", 1, "check: Links resolve.")
            .build();
    Summaries summaries =
        new Summaries(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:links", "Links resolve.\n", "check: A link resolves.")));
    FakeSpecTree tree = new TestSummaryWriterBuilder().tree("specs/check/spec.md", text + "\n");

    String flat = new FlatIndex(8000).render(summaries.served(index, tree));

    assertThat(flat).isEqualTo(line + "\n");
  }

  @Test
  void noGeneratedSummaryLeavesTheIndexUnchanged() {
    Index index =
        new TestIndexBuilder()
            .requirement("specs/check/spec.md", "Links", 1, "check: Links resolve.")
            .build();
    FakeSpecTree tree =
        new TestSummaryWriterBuilder().tree("specs/check/spec.md", "Links resolve.\n");

    Index served = new Summaries(List.of()).served(index, tree);

    assertThat(served).isEqualTo(index);
  }

  @Test
  void keptQueryWordOfOneRequirementRanksThatRequirementFirst() {
    List<String> found = new TestSummaryWriterBuilder().zebraFound("Links resolve.\n");

    assertThat(found).containsExactly("check#requirement:links");
  }

  @Test
  void queriesOfOneRequirementWhoseTextChangedAfterTheyWereWrittenAreNotSearched() {
    List<String> found = new TestSummaryWriterBuilder().zebraFound("Links changed.\n");

    assertThat(found).isEmpty();
  }

  @Test
  void keptSummariesComeInOrderOfRequirementId() {
    GeneratedSummary links = GeneratedSummary.of("check#requirement:links", "L\n", "check: L.");
    GeneratedSummary gates = GeneratedSummary.of("check#requirement:gates", "G\n", "check: G.");

    assertThat(new Summaries(List.of(links, gates)).kept()).containsExactly(gates, links);
  }
}
