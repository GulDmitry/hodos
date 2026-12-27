package dev.hodos.check;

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
        .serving("shop-api", "GET /orders", Map.of("verb", "GET", "path", "/orders"))
        .requesting("shop-web", "cart", "GET /orders");
    return new TestOrgGraphBuilder(base);
  }
}
