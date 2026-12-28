package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class NeighboursTest {

  @Test
  void edgeKindGivenListsOnlyWhatThatKindReaches() {
    Index index =
        new TestIndexBuilder()
            .node("adr#d7", NodeKind.DECISION, "D7", "")
            .node("check#requirement:b", NodeKind.REQUIREMENT, "B", "")
            .node("check#requirement:a", NodeKind.REQUIREMENT, "A", "")
            .edge("adr#d7", EdgeKind.GOVERNS, "check#requirement:b")
            .edge("adr#d7", EdgeKind.GOVERNS, "check#requirement:a")
            .edge("adr#d7", EdgeKind.MENTIONS, "check#requirement:a")
            .build();

    String answer = new Neighbours(index).answer("adr#d7", Optional.of(EdgeKind.GOVERNS));

    assertThat(answer)
        .isEqualTo("governs out check#requirement:a\ngoverns out check#requirement:b\n");
  }

  @Test
  void everyEdgeKindIsListedWithItsDirectionSortedByKindThenIdAndNoUnresolvedEnd() {
    Index index =
        new TestIndexBuilder()
            .node("adr#d7", NodeKind.DECISION, "D7", "")
            .node("check#requirement:a", NodeKind.REQUIREMENT, "A", "")
            .edge("check#requirement:a", EdgeKind.MENTIONS, "adr#d7")
            .edge("adr#d7", EdgeKind.GOVERNS, "check#requirement:a")
            .edge("adr#d7", EdgeKind.MENTIONS, "adr#d9")
            .build();

    String answer = new Neighbours(index).answer("adr#d7", Optional.empty());

    assertThat(answer)
        .isEqualTo("governs out check#requirement:a\nmentions in check#requirement:a\n");
  }

  @Test
  void edgeKindGivenListsBothDirectionsEachMarked() {
    Index index =
        new TestIndexBuilder()
            .node("adr#d7", NodeKind.DECISION, "D7", "")
            .node("check#requirement:r1", NodeKind.REQUIREMENT, "R1", "")
            .node("check#requirement:r2", NodeKind.REQUIREMENT, "R2", "")
            .edge("adr#d7", EdgeKind.MENTIONS, "check#requirement:r1")
            .edge("check#requirement:r2", EdgeKind.MENTIONS, "adr#d7")
            .edge("adr#d7", EdgeKind.GOVERNS, "check#requirement:r2")
            .build();

    String answer = new Neighbours(index).answer("adr#d7", Optional.of(EdgeKind.MENTIONS));

    assertThat(answer)
        .isEqualTo("mentions out check#requirement:r1\nmentions in check#requirement:r2\n");
  }
}
