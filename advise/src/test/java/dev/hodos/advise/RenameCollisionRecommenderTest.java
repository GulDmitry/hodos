package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RenameCollisionRecommenderTest {

  @Test
  void onePrefixOnTwoNodeKindsIsAdvisedNamingBothDeclarations() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("glossary.md", "term:K2", NodeKind.TERM, 2, 2)
            .node("decisions.md", "K2", NodeKind.DECISION, 2, 4)
            .node("decisions.md", "K3", NodeKind.DECISION, 5, 7)
            .node("decisions.md", "D1", NodeKind.DECISION, 8, 9);

    List<Recommendation> advised =
        new RenameCollisionRecommender()
            .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of());

    assertThat(advised)
        .extracting(Recommendation::kind, Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                "rename-collision",
                List.of("decisions.md#K2", "glossary.md#term:K2"),
                "give `K` one meaning: it names decision and term; give all but one kind a new"
                    + " prefix"));
  }
}
