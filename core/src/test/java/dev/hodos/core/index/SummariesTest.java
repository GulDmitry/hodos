package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
    Index index = new TestIndexBuilder().requirement("Links", 1, "check: Links resolve.").build();
    Summaries summaries =
        new Summaries(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:links", "Links resolve.\n", "check: A link resolves.")));
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/check/spec.md", text + "\n"));

    String flat = new FlatIndex(8000).render(summaries.served(index, tree));

    assertThat(flat).isEqualTo(line + "\n");
  }

  @Test
  void noGeneratedSummaryLeavesTheIndexUnchanged() {
    Index index = new TestIndexBuilder().requirement("Links", 1, "check: Links resolve.").build();
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/check/spec.md", "Links resolve.\n"));

    Index served = new Summaries(List.of()).served(index, tree);

    assertThat(served).isEqualTo(index);
  }

  @Test
  void keptQueryWordOfOneRequirementRanksThatRequirementFirst() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:gates", NodeKind.REQUIREMENT, "Gates", "A heading slug.")
            .node("check#requirement:links", NodeKind.REQUIREMENT, "Links", "An anchor resolves.")
            .build();
    Summaries summaries =
        new Summaries(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:links",
                    "Links resolve.\n",
                    "check: A link resolves.",
                    List.of("zebra crossing"),
                    "haiku")));
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/a/spec.md", "Links resolve.\n"));

    List<String> found =
        new Search(summaries.expanded(index, tree), Dense.off()).ranked("zebra", Optional.empty());

    assertThat(found).containsExactly("check#requirement:links");
  }

  @Test
  void queriesOfOneRequirementWhoseTextChangedAfterTheyWereWrittenAreNotSearched() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:gates", NodeKind.REQUIREMENT, "Gates", "A heading slug.")
            .node("check#requirement:links", NodeKind.REQUIREMENT, "Links", "An anchor resolves.")
            .build();
    Summaries summaries =
        new Summaries(
            List.of(
                GeneratedSummary.of(
                    "check#requirement:links",
                    "Links resolve.\n",
                    "check: A link resolves.",
                    List.of("zebra crossing"),
                    "haiku")));
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/a/spec.md", "Links changed.\n"));

    List<String> found =
        new Search(summaries.expanded(index, tree), Dense.off()).ranked("zebra", Optional.empty());

    assertThat(found).isEmpty();
  }

  @Test
  void keptSummariesComeInOrderOfRequirementId() {
    GeneratedSummary links = GeneratedSummary.of("check#requirement:links", "L\n", "check: L.");
    GeneratedSummary gates = GeneratedSummary.of("check#requirement:gates", "G\n", "check: G.");

    assertThat(new Summaries(List.of(links, gates)).kept()).containsExactly(gates, links);
  }
}
