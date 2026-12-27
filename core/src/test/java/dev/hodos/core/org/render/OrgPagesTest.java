package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.FakeSpecFormat;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class OrgPagesTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void everyCapabilityHasOneSpecAndOneFactPageAndEveryStoreAnIndex() {
    Generated generated =
        new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
            .generate(new TestOrgGraphBuilder().shop("An order."));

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

    assertThat(pages.generate(new TestOrgGraphBuilder().shop("An order.")))
        .isEqualTo(pages.generate(new TestOrgGraphBuilder().shop("An order.")));
  }

  @Test
  void aChangedFactChangesTheFingerprintOfItsPagesOnly() {
    OrgPages pages = new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"));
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
        new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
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
    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(new TestOrgGraphBuilder().build())
                .pages())
        .isEmpty();
  }

  @Test
  void factsOfNoContextAreSaidInOneNotice() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact("stray", NodeKind.ENTITY, "Ghost")
            .build();

    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(graph)
                .notices())
        .containsExactly("1 facts belong to no context and are on no page");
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
        .filteredOn(page -> page.path().equals("infrastructure/shop/shop-containers/facts.md"))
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

  @Test
  void diagnosticOfTheReferencesIsOneNoticeWithItsCodeAndSubject() {
    Fragment references =
        new Fragment(
            List.of(),
            List.of(),
            List.of(new Diagnostic("unowned-container", "#container:Shop/Api", List.of())));

    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(new TestOrgGraphBuilder().shop("An order."), references)
                .notices())
        .containsExactly("unowned-container: #container:Shop/Api");
  }

  @Test
  void sourceThatDoesNotParseIsOneNoticeNamingItsFirstLineWhateverTheOtherDiagnostics() {
    Span at = new Span("shop/Order.src", 7, 9);
    Graph read = new TestOrgGraphBuilder().shop("An order.");
    Graph graph =
        new Graph(
            read.nodes(),
            read.edges(),
            List.of(
                new Diagnostic(Diagnostic.UNPARSED_SOURCE, "shop/Order.src", List.of(at)),
                new Diagnostic(Diagnostic.UNPARSED_SOURCE, "shop/Order.src", List.of(at)),
                new Diagnostic("unresolved-reference", "shop/Other.src", List.of(at))));

    assertThat(
            new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
                .generate(graph)
                .notices())
        .containsExactly("unparsed-source: shop/Order.src:7 does not parse");
  }

  @Test
  void topIndexOverItsFanOutBudgetIsOneNotice() {
    Graph graph = new TestOrgGraphBuilder().contexts("Alpha", "Beta");

    assertThat(
            new OrgPages(new Limits(200, 400, 1000, 1), new FakeSpecFormat("### Requirement:"))
                .generate(graph)
                .notices())
        .containsExactly("the top index links 2 stores, past its fan-out budget of 1");
  }

  @Test
  void aChangedFactChangesTheFingerprintOfTheTopIndex() {
    OrgPages pages = new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"));
    Graph changed =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .entity("shop-api", "Order", "An order.")
            .operation("shop-api", "Place", "Order")
            .operation("shop-api", "Cancel", "Order")
            .build();

    Generated before = pages.generate(new TestOrgGraphBuilder().shop("An order."));
    Generated after = pages.generate(changed);

    assertThat(after.pages())
        .filteredOn(page -> page.path().equals(TopIndex.PATH))
        .singleElement()
        .satisfies(page ->
            assertThat(page.fingerprint())
                .isNotEqualTo(
                    before.pages().stream()
                        .filter(each -> each.path().equals(TopIndex.PATH))
                        .findFirst()
                        .orElseThrow()
                        .fingerprint()));
  }
}
