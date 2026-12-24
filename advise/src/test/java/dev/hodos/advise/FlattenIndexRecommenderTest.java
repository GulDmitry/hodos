package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FlattenIndexRecommenderTest {

  @Test
  void requirementReachedByTwoChainsIsNamedAtTheShorterOnesDepth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("index.md", 5)
                .document("a.md", 5)
                .document("b.md", 5)
                .document("c.md", 5)
                .document("d.md", 5)
                .node("c.md", "R9", NodeKind.REQUIREMENT, 2, 3)
                .node("d.md", "R1", NodeKind.REQUIREMENT, 2, 3)
                .link("index.md", "a.md")
                .link("index.md", "d.md")
                .link("a.md", "b.md")
                .link("b.md", "c.md")
                .link("d.md", "c.md")
                .build(),
            Map.of());

    List<Recommendation> advised =
        new FlattenIndexRecommender(Optional.of("index.md"), _ -> false).recommend(tree, List.of());

    assertThat(advised)
        .flatExtracting(Recommendation::clears)
        .containsExactly("depth 2 of `c.md#R9`: `index.md` → `d.md` → `c.md`");
  }

  @Test
  void requirementReachedOnlyThroughThreePagesIsAdvisedTheChainAndOneLevelIndex() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("index.md", 5)
                .document("a.md", 5)
                .document("b.md", 5)
                .document("c.md", 5)
                .node("c.md", "R9", NodeKind.REQUIREMENT, 2, 3)
                .link("index.md", "a.md")
                .link("a.md", "b.md")
                .link("b.md", "c.md")
                .link("c.md", "missing.md")
                .edge("index.md", EdgeKind.MENTIONS, "c.md", true)
                .edge("index.md", EdgeKind.LINKS, "c.md", false)
                .build(),
            Map.of());

    List<Recommendation> advised =
        new FlattenIndexRecommender(Optional.of("index.md"), _ -> false).recommend(tree, List.of());

    assertThat(advised)
        .extracting(
            Recommendation::kind,
            Recommendation::targets,
            Recommendation::change,
            Recommendation::clears)
        .containsExactly(
            tuple(
                "flatten-index",
                List.of("index.md", "c.md#R9"),
                "link every page holding a requirement from `index.md`: a one-level index",
                List.of("depth 3 of `c.md#R9`: `index.md` → `a.md` → `b.md` → `c.md`")));
  }

  @Test
  void requirementOnPageExemptFromNavigabilityIsLeftOutOfTheAdvice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("index.md", 5)
                .document("a.md", 5)
                .document("b.md", 5)
                .document("c.md", 5)
                .node("b.md", "R5", NodeKind.REQUIREMENT, 2, 3)
                .node("c.md", "R9", NodeKind.REQUIREMENT, 2, 3)
                .link("index.md", "a.md")
                .link("a.md", "b.md")
                .link("b.md", "c.md")
                .build(),
            Map.of());

    List<Recommendation> advised =
        new FlattenIndexRecommender(
                Optional.of("index.md"),
                finding -> "navigability".equals(finding.gate()) && "b.md".equals(finding.path()))
            .recommend(tree, List.of());

    assertThat(advised)
        .extracting(Recommendation::targets)
        .containsExactly(List.of("index.md", "c.md#R9"));
  }

  @Test
  void treeWithoutAnEntryPageOrWithEveryRequirementOneLinkAwayGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("index.md", 5)
                .document("a.md", 5)
                .document("b.md", 5)
                .node("index.md", "R0", NodeKind.REQUIREMENT, 2, 3)
                .node("a.md", "R1", NodeKind.REQUIREMENT, 2, 3)
                .node("b.md", "R2", NodeKind.REQUIREMENT, 2, 3)
                .link("index.md", "a.md")
                .build(),
            Map.of());

    assertThat(
            new FlattenIndexRecommender(Optional.of("index.md"), _ -> false)
                .recommend(tree, List.of()))
        .isEmpty();
    assertThat(new FlattenIndexRecommender(Optional.empty(), _ -> false).recommend(tree, List.of()))
        .isEmpty();
  }
}
