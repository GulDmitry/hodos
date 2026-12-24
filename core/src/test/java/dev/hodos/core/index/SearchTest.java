package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

class SearchTest {

  @Test
  void wordOfOneTitleAndOtherBodiesRanksThatRequirementFirst() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:links", NodeKind.REQUIREMENT, "Links", "An anchor resolves.")
            .node("check#requirement:anchor", NodeKind.REQUIREMENT, "Anchor", "A heading slug.")
            .node("check#requirement:pages", NodeKind.REQUIREMENT, "Pages", "Each anchor exists.")
            .build();

    String answer = new Search(index, Dense.off()).answer("anchor", Optional.empty());

    assertThat(answer)
        .startsWith("check#requirement:anchor requirement Anchor\n")
        .contains("check#requirement:links", "check#requirement:pages");
  }

  @Test
  void kindDecisionLimitsTheResultToDecisions() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:gates", NodeKind.REQUIREMENT, "Gates", "A gate reads.")
            .node("decisions#d7", NodeKind.DECISION, "D7", "Every gate reads one tree.")
            .build();

    String answer = new Search(index, Dense.off()).answer("gate", Optional.of(NodeKind.DECISION));

    assertThat(answer).isEqualTo("decisions#d7 decision D7\n");
  }

  @Property
  boolean equalScoresAreOrderedByCanonicalId(
      @ForAll @Size(min = 2, max = 8) Set<@AlphaChars @StringLength(min = 1, max = 6) String> ids) {
    TestIndexBuilder builder = new TestIndexBuilder();
    ids.forEach(id -> builder.node(id, NodeKind.REQUIREMENT, "Gates", "A gate reads."));

    String answer = new Search(builder.build(), Dense.off()).answer("gate", Optional.empty());

    return answer.equals(
        ids.stream().sorted().map(id -> id + " requirement Gates\n").collect(Collectors.joining()));
  }

  @Test
  void queryNoNodeHoldsGivesEmptyResult() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:gates", NodeKind.REQUIREMENT, "Gates", "A gate reads.")
            .build();

    assertThat(new Search(index, Dense.off()).answer("anchor", Optional.empty())).isEmpty();
  }

  @Test
  void embeddingModelConfiguredListsNodeNoQueryWordHoldsAfterTheOneMatching() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:links", NodeKind.REQUIREMENT, "Links", "An anchor resolves.")
            .node("check#requirement:pages", NodeKind.REQUIREMENT, "Pages", "A page exists.")
            .build();
    Dense dense =
        new Dense(
            new Vectors(
                "m1",
                new TreeMap<>(
                    Map.of(
                        "check#requirement:links", new Vector("h", List.of(0.0, 1.0)),
                        "check#requirement:pages", new Vector("h", List.of(1.0, 0.0))))),
            _ -> List.of(1.0, 0.0),
            10);

    String answer = new Search(index, dense).answer("anchor", Optional.empty());

    assertThat(answer)
        .isEqualTo(
            """
            check#requirement:links requirement Links
            check#requirement:pages requirement Pages
            """);
  }
}
