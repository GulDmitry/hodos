package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Store;
import org.junit.jupiter.api.Test;

class StoresTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void businessStoreIsOneContextAndInfrastructureStoreIsOneSystem() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .system("Shop", "Api")
            .entity("shop-api", "Order", "An order.")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores())
        .extracting(StorePlan::folder, StorePlan::kind)
        .containsExactly(
            tuple("business/checkout", Store.BUSINESS),
            tuple("infrastructure/shop", Store.INFRASTRUCTURE));
    assertThat(planned.stores().getLast().capabilities().getFirst().facts()).hasSize(1);
  }

  @Test
  void factNamedByTwoContextsIsHomedInItsOwnersAndLinkedFromTheOther() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout", "Billing")
            .entity("shop-api", "Order", "An order.")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores())
        .extracting(StorePlan::folder)
        .containsExactly("business/billing", "business/checkout");
    assertThat(planned.stores().getFirst().capabilities().getFirst().facts()).hasSize(1);
    assertThat(planned.stores().getLast().capabilities().getFirst().links())
        .singleElement()
        .satisfies(link -> {
          assertThat(link.fact()).isEqualTo("#entity:Order");
          assertThat(link.store()).isEqualTo("business/billing");
          assertThat(link.capability()).isEqualTo("order");
        });
  }

  @Test
  void twoLayersOfOneMountNamingOneFieldGiveTwoFactIds() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact("shop-api", NodeKind.FIELD, "tbl:orders.total")
            .fact("shop-api", NodeKind.FIELD, "jpa:orders.total")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores().getFirst().capabilities())
        .singleElement()
        .satisfies(capability ->
            assertThat(capability.facts())
                .extracting(Fact::id)
                .containsExactly("#field:jpa:orders.total", "#field:tbl:orders.total"));
  }

  @Test
  void factInNoOwnedRepositoryIsCountedAndOnNoPage() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact("stray", NodeKind.ENTITY, "Ghost")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.unhomed()).isEqualTo(1);
    assertThat(planned.stores()).isEmpty();
  }

  @Test
  void fieldNamedTableDotColumnIsInTheCapabilityOfItsTable() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact("shop-api", NodeKind.FIELD, "schema:invoice.id")
            .fact("shop-api", NodeKind.FIELD, "schema:payment.id")
            .build();

    Planned planned = new Stores(new Limits(10, 400, 1000, 20)).plan(graph);

    assertThat(planned.stores().getFirst().capabilities())
        .extracting(Capability::name)
        .containsExactly("invoice", "payment");
  }

  @Test
  void storeOfItsOwnFactsNamedByAnotherContextCarriesItsNamedElsewherePage() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Alpha", "Beta")
            .container("shop-web", "Web", "Beta")
            .entity("shop-api", "Order", "An order.")
            .entity("shop-web", "Cart", "A cart.")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores())
        .extracting(StorePlan::folder)
        .containsExactly("business/alpha", "business/beta");
    assertThat(planned.stores().getLast().capabilities())
        .extracting(Capability::name)
        .containsExactly("cart", "named-elsewhere");
  }

  @Test
  void storesAreListedByFolderWhateverTheOrderTheyWerePlanned() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Alpha", "Beta")
            .container("shop-web", "Web", "Gamma")
            .entity("shop-api", "Order", "An order.")
            .entity("shop-web", "Cart", "A cart.")
            .build();

    Planned planned = new Stores(limits.roomy()).plan(graph);

    assertThat(planned.stores())
        .extracting(StorePlan::folder)
        .containsExactly("business/alpha", "business/beta", "business/gamma");
  }
}
