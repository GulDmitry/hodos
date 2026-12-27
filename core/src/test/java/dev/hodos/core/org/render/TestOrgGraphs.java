package dev.hodos.core.org.render;

import dev.hodos.core.graph.Graph;
import java.util.List;

final class TestOrgGraphs {

  private TestOrgGraphs() {}

  static Graph shop(String description) {
    return new TestOrgGraphBuilder()
        .container("shop-api", "Api", "Checkout")
        .entity("shop-api", "Order", description)
        .operation("shop-api", "Place", "Order")
        .build();
  }

  static Graph shopWithCancel() {
    return new TestOrgGraphBuilder()
        .container("shop-api", "Api", "Checkout")
        .entity("shop-api", "Order", "An order.")
        .operation("shop-api", "Place", "Order")
        .operation("shop-api", "Cancel", "Order")
        .build();
  }

  static Graph contexts(String... contexts) {
    TestOrgGraphBuilder builder = new TestOrgGraphBuilder();
    for (String context : contexts) {
      builder
          .container("repo-" + context, "Api" + context, context)
          .entity("repo-" + context, "E" + context, "d");
    }
    return builder.build();
  }

  static List<String> dependenciesOf(TestOrgGraphBuilder graph, String folder) {
    return new Stores(new TestLimitsBuilder().roomy())
        .plan(graph.build()).stores().stream()
            .filter(store -> store.folder().equals(folder))
            .findFirst()
            .orElseThrow()
            .capabilities()
            .getFirst()
            .dependencies();
  }
}
