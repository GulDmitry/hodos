package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class IntentCoverageRecommenderTest {

  @Test
  void capabilityWithUnspecifiedFactsIsAdvisedWithItsCount() {
    CanonicalId first = new CanonicalId("#operation:a");
    CanonicalId second = new CanonicalId("#operation:b");
    CanonicalId capability = new CanonicalId("cart#capability:cart");
    Span code = new Span("api/A.java", 1, 2);
    Span spec = new Span("business/ordering/cart/spec.md", 5, 5);
    GraphBuilder builder = new GraphBuilder();
    builder.add(
        new Fragment(
            List.of(
                new Node(first, NodeKind.OPERATION, "code", code),
                new Node(second, NodeKind.OPERATION, "code", code),
                new Node(
                    capability,
                    NodeKind.CAPABILITY,
                    "spec",
                    new Span("business/ordering/cart/spec.md", 1, 9))),
            List.of(
                new Edge(
                    new CanonicalId("cart#requirement:r"),
                    EdgeKind.SPECIFIES,
                    first,
                    spec,
                    "a",
                    "a")),
            List.of()));
    Graph graph = builder.build();

    List<Recommendation> advised =
        new IntentCoverageRecommender()
            .recommend(
                new FakeSpecTree(
                    graph,
                    Map.of(),
                    new TreeMap<>(),
                    Map.of(
                        "business/ordering/cart/facts.md",
                        "| `#operation:a` | a |\n| `#operation:b` | b |\n")),
                List.of());

    assertThat(advised)
        .extracting(Recommendation::kind, Recommendation::change)
        .containsExactly(
            tuple(
                "intent-coverage",
                "write requirements specifying the 1 of 2 facts of `cart#capability:cart` that no"
                    + " requirement specifies"));
  }
}
