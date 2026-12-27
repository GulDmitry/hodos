package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.FakeSpecFormat;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class OrgPagesTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void everyCapabilityHasOneSpecAndOneFactPageAndEveryStoreAnIndex() {
    Generated generated =
        new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
            .generate(TestOrgGraphs.shop("An order."));

    assertThat(generated.pages())
        .extracting(Page::path)
        .containsExactly(
            "business/checkout/order/spec.md",
            "business/checkout/order/facts.md",
            "business/checkout/README.md",
            "README.md");
    assertThat(generated.notices()).isEmpty();
  }

  @Test
  void generatingTwiceGivesEqualPages() {
    OrgPages pages = new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"));

    assertThat(pages.generate(TestOrgGraphs.shop("An order.")))
        .isEqualTo(pages.generate(TestOrgGraphs.shop("An order.")));
  }

  @Test
  void treeWithNoFactsGeneratesNoPage() {
    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(new TestOrgGraphBuilder().build())
                .pages())
        .isEmpty();
  }

  @Test
  void requestOfOneRepositoryToAnOperationOfAnotherIsOneDependencyOnTheSystemsPage() {
    Graph graph =
        new TestOrgGraphBuilder()
            .system("Shop", "Api", "Web")
            .container("shop-api", "Api", "Checkout")
            .container("shop-web", "Web", "Checkout")
            .operation("shop-api", "GET /orders", "")
            .requesting("shop-web", "Orders", "GET /orders")
            .build();

    Generated generated =
        new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:")).generate(graph);

    assertThat(generated.pages())
        .filteredOn(page -> "infrastructure/shop/shop-containers/facts.md".equals(page.path()))
        .singleElement()
        .satisfies(page ->
            assertThat(page.body())
                .contains("## Depends on")
                .contains("- `#container:Shop/Web` depends on `#container:Shop/Api`"));
  }

  @Test
  void factsNamedByManyContextsLandOnOnePageAndEveryPageFitsItsBudget() {
    TestOrgGraphBuilder builder =
        new TestOrgGraphBuilder().container("shop-api", "Api", "Alpha", "Beta", "Gamma");
    IntStream.range(0, 150)
        .forEach(index -> builder.entity("shop-api", "Entity" + (1000 + index), "d"));

    Generated generated =
        new OrgPages(new Limits(30, 400, 1000, 20), new FakeSpecFormat("### Requirement:"))
            .generate(builder.build());

    assertThat(generated.pages())
        .filteredOn(page -> page.path().endsWith("/facts.md"))
        .allSatisfy(page -> assertThat(page.text().lines().count()).isLessThanOrEqualTo(30));
    assertThat(
            IntStream.range(0, 150)
                .filter(index ->
                    generated.pages().stream()
                            .filter(page ->
                                page.text().contains("`#entity:Entity" + (1000 + index) + "`"))
                            .count()
                        != 1)
                .count())
        .isZero();
  }
}
