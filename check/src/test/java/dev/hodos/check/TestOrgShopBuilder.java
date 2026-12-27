package dev.hodos.check;

import dev.hodos.core.graph.NodeKind;
import java.util.Map;

final class TestOrgShopBuilder {

  TestOrgGraphBuilder shop() {
    var base = new dev.hodos.core.org.render.TestOrgGraphBuilder();
    base.container("shop-api", "Api", "Checkout")
        .entity("shop-api", "Order", "An order.")
        .operation("shop-api", "Place", "Order");
    return new TestOrgGraphBuilder(base);
  }

  TestOrgGraphBuilder webCallingApi() {
    var base = new dev.hodos.core.org.render.TestOrgGraphBuilder();
    base.container("shop-api", "Api", "Checkout")
        .container("shop-web", "Web", "Checkout")
        .fact(
            NodeKind.OPERATION, "shop-api", "GET /orders", Map.of("verb", "GET", "path", "/orders"))
        .fact(NodeKind.MESSAGE, "shop-web", "cart", Map.of("request", "GET /orders"));
    return new TestOrgGraphBuilder(base);
  }
}
