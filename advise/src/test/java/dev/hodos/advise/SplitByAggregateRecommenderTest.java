package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SplitByAggregateRecommenderTest {

  @Test
  void capabilityOverItsBudgetIsAdvisedToSplitNamingTheAggregate() {
    String order = CanonicalId.declared("code/a.java", "o1").value();
    String second = CanonicalId.declared("code/a.java", "o2").value();
    String invoice = CanonicalId.declared("code/b.java", "i1").value();
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .fielded("code/a.java", "o1", NodeKind.OPERATION, Map.of("entity", "Order"))
                .fielded("code/a.java", "o2", NodeKind.OPERATION, Map.of("entity", "Order"))
                .fielded("code/b.java", "i1", NodeKind.OPERATION, Map.of("entity", "Invoice"))
                .build(),
            Map.of(),
            new TreeMap<>(),
            Map.of(
                "business/ordering/cart/facts.md",
                "| `" + order + "` | a |\n| `" + second + "` | b |\n| `" + invoice + "` | c |\n"));

    List<Recommendation> advised =
        new SplitByAggregateRecommender()
            .recommend(
                tree,
                List.of(
                    new Finding(
                        "size",
                        "business/ordering/cart/facts.md",
                        1,
                        "page `business/ordering/cart/facts.md` has 900 lines, over its budget of"
                            + " 200")));

    assertThat(advised)
        .extracting(Recommendation::kind, Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                "split-by-aggregate",
                List.of("business/ordering/cart/facts.md", "Order", "Invoice"),
                "split `business/ordering/cart/facts.md` by aggregate: `Order` (2 facts),"
                    + " `Invoice` (1 facts)"));
  }
}
