package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AcceptanceLinkRecommenderTest {

  @Test
  void requirementWithoutTestsEdgeIsAdvisedAnAcceptanceLinkUnderTheUnmeasuredHeading() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("a.md", "R1", NodeKind.REQUIREMENT, 2, 3)
            .node("a.md", "R2", NodeKind.REQUIREMENT, 4, 5)
            .node("SignInTest.java", "signsIn", NodeKind.TEST, 9, 12)
            .edge("SignInTest.java#signsIn", EdgeKind.TESTS, "a.md#R1", true);

    List<Recommendation> advised =
        new AcceptanceLinkRecommender()
            .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of());

    assertThat(advised)
        .extracting(
            Recommendation::kind,
            Recommendation::targets,
            recommendation -> recommendation.evidence().measured())
        .containsExactly(tuple("acceptance-link", List.of("a.md", "a.md#R2"), false));
  }

  @Test
  void requirementOnlyAnUnresolvedTestsEdgeNamesIsStillAdvisedAnAcceptanceLink() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("a.md", "R1", NodeKind.REQUIREMENT, 2, 3)
            .node("SignInTest.java", "signsIn", NodeKind.TEST, 9, 12)
            .edge("SignInTest.java#signsIn", EdgeKind.TESTS, "a.md#R1", false);

    assertThat(
            new AcceptanceLinkRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::targets)
        .containsExactly(List.of("a.md", "a.md#R1"));
  }

  @Test
  void profileReadingNoTestsGivesNoAcceptanceLink() {
    TestGraphBuilder graph = new TestGraphBuilder().node("a.md", "R1", NodeKind.REQUIREMENT, 2, 3);

    assertThat(
            new AcceptanceLinkRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }
}
