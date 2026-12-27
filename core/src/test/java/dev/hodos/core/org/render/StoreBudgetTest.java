package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import org.junit.jupiter.api.Test;

class StoreBudgetTest {

  @Test
  void storePastTheFlatIndexCapBecomesTwoStores() {
    TestOrgGraphBuilder builder =
        new TestOrgGraphBuilder().container("shop-api", "Api", "Checkout");
    for (String name : new String[] {"Order", "Cart", "Invoice", "Payment"}) {
      builder.entity("shop-api", name, "A " + name + ".");
    }

    Planned planned = new Stores(new Limits(10, 400, 60, 20)).plan(builder.build());

    assertThat(planned.stores()).extracting(StorePlan::name).startsWith("checkout", "checkout-2");
    assertThat(planned.stores().stream().mapToInt(store -> store.capabilities().size()).sum())
        .isEqualTo(4);
  }

  @Test
  void storePastTheFanOutBudgetGetsNoSecondLevelButOneSecondStore() {
    TestOrgGraphBuilder builder =
        new TestOrgGraphBuilder().container("shop-api", "Api", "Checkout");
    for (String name : new String[] {"Order", "Cart", "Invoice", "Payment", "Refund"}) {
      builder.entity("shop-api", name, "A " + name + ".");
    }

    Planned planned = new Stores(new Limits(10, 400, 1000, 2)).plan(builder.build());

    assertThat(planned.stores()).hasSize(3);
    assertThat(planned.stores())
        .allSatisfy(store -> assertThat(store.capabilities()).hasSizeLessThanOrEqualTo(2));
    assertThat(planned.stores())
        .extracting(StorePlan::folder)
        .containsExactly("business/checkout", "business/checkout-2", "business/checkout-3");
  }

  @Test
  void storeWithAsManyCapabilitiesAsTheFanOutBudgetStaysOneStore() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .entity("shop-api", "Order", "An order.")
            .entity("shop-api", "Cart", "A cart.")
            .build();

    Planned planned = new Stores(new Limits(10, 400, 1000, 2)).plan(graph);

    assertThat(planned.stores()).hasSize(1);
  }

  @Test
  void storeWhoseIndexFillsTheFlatIndexCapExactlyStaysOneStore() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .entity("shop-api", "Order", "An order.")
            .entity("shop-api", "Cart", "A cart.")
            .build();

    assertThat(new Stores(new Limits(10, 400, 41, 2)).plan(graph).stores()).hasSize(1);
    assertThat(new Stores(new Limits(10, 400, 40, 2)).plan(graph).stores()).hasSize(2);
  }
}
