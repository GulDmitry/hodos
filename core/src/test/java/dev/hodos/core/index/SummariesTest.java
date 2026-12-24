package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SummariesTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "Links resolve or fail. | check#requirement:links check: Links resolve.",
        "Links resolve. | check#requirement:links check: A link resolves."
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
}
