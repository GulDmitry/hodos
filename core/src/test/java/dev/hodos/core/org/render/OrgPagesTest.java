package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class OrgPagesTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void everyCapabilityHasASpecAndAFactPageAndEveryStoreAnIndex() {
    Generated generated =
        new OrgPages(limits.roomy()).generate(new TestOrgGraphBuilder().shop("An order."));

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
    OrgPages pages = new OrgPages(limits.roomy());

    assertThat(pages.generate(new TestOrgGraphBuilder().shop("An order.")))
        .isEqualTo(pages.generate(new TestOrgGraphBuilder().shop("An order.")));
  }

  @Test
  void aChangedFactChangesTheFingerprintOfItsPagesOnly() {
    OrgPages pages = new OrgPages(limits.roomy());
    Graph changed =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .entity("shop-api", "Order", "An order.")
            .operation("shop-api", "Place", "Order")
            .operation("shop-api", "Cancel", "Order")
            .build();

    Generated before = pages.generate(new TestOrgGraphBuilder().shop("An order."));
    Generated after = pages.generate(changed);

    assertThat(after.pages().getFirst().fingerprint())
        .isNotEqualTo(before.pages().getFirst().fingerprint());
  }

  @Test
  void pageTextStartsWithTheHeaderNamingItsSourcesAndNothingElseIsGenerated() {
    Page page =
        new OrgPages(limits.roomy())
            .generate(new TestOrgGraphBuilder().shop("An order."))
            .pages()
            .getFirst();

    String first = page.text().lines().findFirst().orElseThrow();

    assertThat(Page.isGenerated(first)).isTrue();
    assertThat(first).contains(page.fingerprint());
    assertThat(Page.isGenerated("# A written page")).isFalse();
  }

  @Test
  void treeWithNoFactsGeneratesNoPage() {
    assertThat(new OrgPages(limits.roomy()).generate(new TestOrgGraphBuilder().build()).pages())
        .isEmpty();
  }

  @Test
  void factsOfNoContextAreSaidInANotice() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact("stray", NodeKind.ENTITY, "Ghost")
            .build();

    assertThat(new OrgPages(limits.roomy()).generate(graph).notices())
        .containsExactly("1 facts belong to no context and are on no page");
  }

  @Test
  void requestOfOneRepositoryToAnOperationOfAnotherIsADependencyOnTheSystemsPage() {
    Graph graph =
        new TestOrgGraphBuilder()
            .system("Shop", "Api", "Web")
            .container("shop-api", "Api", "Checkout")
            .container("shop-web", "Web", "Checkout")
            .operation("shop-api", "GET /orders", "")
            .requesting("shop-web", "Orders", "GET /orders")
            .build();

    Generated generated = new OrgPages(limits.roomy()).generate(graph);

    assertThat(generated.pages())
        .filteredOn(page -> page.path().equals("infrastructure/shop/shop-containers/facts.md"))
        .singleElement()
        .satisfies(page ->
            assertThat(page.body())
                .contains("## Depends on")
                .contains("- `#container:Shop/Web` depends on `#container:Shop/Api`"));
  }
}
