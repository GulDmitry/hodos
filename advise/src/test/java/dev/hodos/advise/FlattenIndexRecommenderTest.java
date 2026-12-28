package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Graph;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FlattenIndexRecommenderTest {

  private final FakeSpecTree tree =
      new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Map.of());

  @Test
  void requirementsTheNavigabilityGateFindsDeepAreAdvisedOneLevelIndexClearingTheirFindings() {
    List<Finding> findings =
        List.of(
            new Finding(
                "navigability",
                "c.md",
                2,
                "requirement `c.md#R9` is 3 links from the index `index.md`"),
            new Finding(
                "navigability",
                "b.md",
                4,
                "requirement `b.md#R5` is 2 links from the index `index.md`"),
            new Finding("navigability", "index.md", 1, "index page `index.md` links 40 pages"),
            new Finding(
                "size", "c.md", 2, "requirement `c.md#R1` is 3 links from the index `index.md`"));

    List<Recommendation> advised =
        new FlattenIndexRecommender(List.of("index.md")).recommend(tree, findings);

    assertThat(advised)
        .extracting(
            Recommendation::kind,
            Recommendation::targets,
            Recommendation::change,
            Recommendation::clears)
        .containsExactly(
            tuple(
                "flatten-index",
                List.of("index.md", "b.md#R5", "c.md#R9"),
                "link every page holding a requirement from `index.md`: a one-level index",
                List.of(
                    "b.md:4: requirement `b.md#R5` is 2 links from the index `index.md`",
                    "c.md:2: requirement `c.md#R9` is 3 links from the index `index.md`")));
  }

  @Test
  void treeWithoutAnEntryPageOrWithoutDepthFindingGivesNothing() {
    List<Finding> deep =
        List.of(
            new Finding(
                "navigability",
                "c.md",
                2,
                "requirement `c.md#R9` is 3 links from the index `index.md`"));

    assertThat(new FlattenIndexRecommender(List.of("index.md")).recommend(tree, List.of()))
        .isEmpty();
    assertThat(new FlattenIndexRecommender(List.of()).recommend(tree, deep)).isEmpty();
  }

  @Test
  void requirementDeepUnderOneOfTwoStoreIndexesIsAdvisedToLinkFromThatStoresIndex() {
    List<Finding> findings =
        List.of(
            new Finding(
                "navigability",
                "business/a/x/spec.md",
                2,
                "requirement `business/a/x/spec.md#R1` is 3 links from the index"
                    + " `business/a/index.md`, `business/b/index.md`"));

    List<Recommendation> advised =
        new FlattenIndexRecommender(List.of("business/*/index.md")).recommend(tree, findings);

    assertThat(advised)
        .extracting(Recommendation::targets)
        .containsExactly(List.of("business/a/index.md", "business/a/x/spec.md#R1"));
  }
}
