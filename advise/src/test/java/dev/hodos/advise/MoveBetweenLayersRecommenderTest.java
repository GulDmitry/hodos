package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.finding.Finding;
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
import org.junit.jupiter.api.Test;

class MoveBetweenLayersRecommenderTest {

  @Test
  void sentenceNamingOneHostIsAdvisedToMoveToItsSystemsStore() {
    GraphBuilder builder = new GraphBuilder();
    CanonicalId instance = new CanonicalId("#instance:Prod/host1/Shop/Api");
    CanonicalId container = new CanonicalId("#container:Shop/Api");
    Span model = new Span("model/workspace.json", 3, 4);
    builder.add(
        new Fragment(
            List.of(new Node(instance, NodeKind.INSTANCE, "architecture", model)),
            List.of(new Edge(instance, EdgeKind.RUNS, container, model, "Api", "Api")),
            List.of()));
    Graph graph = builder.build();

    List<Recommendation> advised =
        new MoveBetweenLayersRecommender()
            .recommend(
                new FakeSpecTree(graph, Map.of()),
                List.of(
                    new Finding(
                        "layers",
                        "business/ordering/cart/spec.md",
                        12,
                        "a business requirement names the host `host1`; the infrastructure store"
                            + " of its system holds it",
                        true)));

    assertThat(advised)
        .extracting(Recommendation::kind, Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                "move-between-layers",
                List.of("business/ordering/cart/spec.md:12", "infrastructure/shop"),
                "move the sentence naming the host `host1` to the store `infrastructure/shop`"));
  }
}
