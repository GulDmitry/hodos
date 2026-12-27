package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.cli.compose.FakeSpecTree;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.org.draft.DraftRequest;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class DraftRequestsTest {

  @Test
  void aRequestHoldsTheFactPageTheDescribedContainersTheCopyKeysAndTheTestNames() {
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("shop"),
                    NodeKind.CONTAINER,
                    "model",
                    new Span("shop.md", 1, 1),
                    new TreeMap<>(Map.of("description", "Takes orders"))),
                new Node(
                    new CanonicalId("empty"),
                    NodeKind.CONTAINER,
                    "model",
                    new Span("empty.md", 1, 1),
                    new TreeMap<>(Map.of("description", " "))),
                new Node(
                    new CanonicalId("orders.title"),
                    NodeKind.COPY_KEY,
                    "copy",
                    new Span("en.json", 1, 1)),
                new Node(
                    new CanonicalId("OrderTest"),
                    NodeKind.TEST,
                    "test",
                    new Span("OrderTest.java", 1, 1))),
            List.of(),
            List.of());

    DraftRequest request =
        DraftRequests.of(
            "orders",
            new FakeSpecTree(graph, Map.of("store/facts.md", "# facts\n")),
            "store/facts.md",
            "store");

    assertThat(request.factPage()).isEqualTo("# facts\n");
    assertThat(request.descriptions()).containsExactly("shop: Takes orders");
    assertThat(request.copyKeys()).containsExactly("orders.title");
    assertThat(request.testNames()).containsExactly("OrderTest");
  }

  @Test
  void aRequestHoldsTheGlossaryTermsOfTheStoreOnly() {
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("order"),
                    NodeKind.TERM,
                    "glossary",
                    new Span("store/glossary.md", 1, 1)),
                new Node(
                    new CanonicalId("invoice"),
                    NodeKind.TERM,
                    "glossary",
                    new Span("other/glossary.md", 1, 1))),
            List.of(),
            List.of());

    DraftRequest request =
        DraftRequests.of(
            "orders",
            new FakeSpecTree(graph, Map.of("store/facts.md", "# facts\n")),
            "store/facts.md",
            "store");

    assertThat(request.glossary()).containsExactly("order");
  }
}
