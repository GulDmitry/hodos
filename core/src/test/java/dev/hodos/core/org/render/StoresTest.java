package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.org.Store;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Nested;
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

  @Nested
  class Splitting {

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

  @Nested
  class Dependencies {

    @Test
    void containerSummaryHoldsItsDescriptionBesideItsTechnology() {
      Graph graph =
          new TestOrgGraphBuilder()
              .system("Shop", "Api", "Web")
              .with(
                  new Node(
                      new CanonicalId("#container:Shop/Api"),
                      NodeKind.CONTAINER,
                      "architecture",
                      new Span("model/workspace.json", 1, 1),
                      new TreeMap<>(
                          Map.of("technology", "Spring Boot", "description", "Takes orders."))))
              .build();

      Planned planned = new Stores(limits.roomy()).plan(graph);

      assertThat(planned.stores().getFirst().capabilities().getFirst().facts())
          .extracting(Fact::id, Fact::summary)
          .containsExactly(
              tuple("#container:Shop/Api", "Takes orders. (Spring Boot)"),
              tuple("#container:Shop/Web", "Spring Boot"));
    }

    @Test
    void onlyDependsOnAndConsumesEdgesBetweenContainersOfTheSystemAreItsDependencies() {
      Graph graph =
          new TestOrgGraphBuilder()
              .system("Shop", "Api", "Web")
              .system("Other", "X")
              .container("shop-web", "Web", "Checkout")
              .linked("#container:Shop/Web", EdgeKind.DEPENDS_ON, "#container:Shop/Api", "GET /x")
              .linked("#container:Shop/Web", EdgeKind.CONSUMES, "#container:Shop/Api", "")
              .linked("#container:Shop/Web", EdgeKind.PART_OF, "#container:Shop/Api", "")
              .linked("#container:Shop/Web", EdgeKind.DEPENDS_ON, "#context:Checkout", "")
              .linked("#container:Other/X", EdgeKind.DEPENDS_ON, "#container:Shop/Api", "")
              .build();

      Planned planned = new Stores(limits.roomy()).plan(graph);

      assertThat(planned.stores())
          .filteredOn(store -> "infrastructure/shop".equals(store.folder()))
          .singleElement()
          .satisfies(store ->
              assertThat(store.capabilities().getFirst().dependencies())
                  .containsExactly(
                      "`#container:Shop/Web` consumes `#container:Shop/Api`",
                      "`#container:Shop/Web` depends on `#container:Shop/Api`: GET /x"));
      assertThat(planned.stores())
          .filteredOn(store -> "infrastructure/other".equals(store.folder()))
          .singleElement()
          .satisfies(store ->
              assertThat(store.capabilities().getFirst().dependencies())
                  .containsExactly("`#container:Other/X` depends on `#container:Shop/Api`"));
    }

    @Test
    void dependencyBetweenTwoRepositoriesIsOneBetweenTheContainersTheyOwn() {
      TestOrgGraphBuilder graph =
          new TestOrgGraphBuilder()
              .system("Shop", "Api", "Web")
              .container("shop-api", "Api")
              .container("shop-web", "Web")
              .linked("#repository:shop-web", EdgeKind.DEPENDS_ON, "#repository:shop-api", "");

      assertThat(new TestOrgShopsBuilder().dependenciesOf(graph, "infrastructure/shop"))
          .containsExactly("`#container:Shop/Web` depends on `#container:Shop/Api`");
    }

    @Test
    void nodeOfAnotherKindPartOfOneSystemIsNoContainerFactOfIt() {
      Graph graph =
          new TestOrgGraphBuilder()
              .system("Shop", "Api")
              .fact("shop-api", NodeKind.ENTITY, "Order")
              .linked("#entity:Order", EdgeKind.PART_OF, "#system:Shop", "")
              .build();

      Planned planned = new Stores(limits.roomy()).plan(graph);

      assertThat(planned.stores())
          .singleElement()
          .satisfies(store -> assertThat(store.capabilities().getFirst().facts()).hasSize(1));
    }
  }
}
