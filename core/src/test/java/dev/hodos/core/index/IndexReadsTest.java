package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IndexReadsTest {

  @Test
  void whenAnInMemoryIndexIsAskedByKeyThenItAnswersWhatItsListsHold() {
    IndexReads reads =
        new TestIndexBuilder()
            .node("check#requirement:b", NodeKind.REQUIREMENT, "B", "gate reads")
            .node("check#requirement:a", NodeKind.REQUIREMENT, "A", "gate links")
            .node("check#requirement:c", NodeKind.REQUIREMENT, "C", "gate")
            .edge("check#requirement:a", EdgeKind.MENTIONS, "check#requirement:b")
            .build();

    assertThat(reads.node("check#requirement:a")).map(IndexNode::title).contains("A");
    assertThat(reads.node("check#requirement:z")).isEmpty();
    assertThat(reads.edges("check#requirement:b", Optional.empty(), 0, 10))
        .extracting(IndexEdge::from, IndexEdge::to)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("check#requirement:a", "check#requirement:b"));
    assertThat(reads.edges("check#requirement:b", Optional.of(EdgeKind.GOVERNS), 0, 10)).isEmpty();
    PostingList gate = reads.postings("gate");
    assertThat(gate.count()).isEqualTo(3);
    assertThat(gate.blockCount()).isEqualTo(1);
    assertThat(gate.block(0))
        .extracting(Posting::node)
        .containsExactly("check#requirement:a", "check#requirement:b", "check#requirement:c");
    assertThat(reads.postings("zebra").count()).isZero();
    assertThat(reads.requirements("check#requirement:a", 5))
        .extracting(IndexNode::id)
        .containsExactly("check#requirement:b", "check#requirement:c");
    assertThat(reads.requirements("", 1))
        .extracting(IndexNode::id)
        .containsExactly("check#requirement:a");
  }
}
