package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TopIndexTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void topIndexLinksEveryStoreOnceAndStaysUnderItsFanOut() {
    Planned planned =
        new Stores(limits.roomy())
            .plan(new TestOrgShopsBuilder().contexts("Checkout", "Billing", "Shipping"));

    String index = TopIndex.render(planned.stores());

    assertThat(index)
        .contains("- [business/billing](business/billing/README.md): 1 capabilities, 1 facts")
        .containsSubsequence("business/billing", "business/checkout", "business/shipping");
    assertThat(index.lines().filter(line -> line.startsWith("- "))).hasSize(3);
    assertThat(TopIndex.over(planned.stores(), 3)).isEmpty();
  }

  @Test
  void topIndexNamesTheFanOutItsStoresPass() {
    assertThat(
            TopIndex.over(
                new Stores(limits.roomy())
                    .plan(new TestOrgShopsBuilder().contexts("Checkout", "Billing", "Shipping"))
                    .stores(),
                2))
        .hasValueSatisfying(
            notice -> assertThat(notice).contains("3 stores", "fan-out budget of 2"));
  }

  @Test
  void storeIndexLinksEveryCapabilityWithItsFactCounts() {
    StorePlan store =
        new Stores(limits.roomy())
            .plan(new TestOrgShopsBuilder().contexts("Checkout"))
            .stores()
            .getFirst();

    assertThat(StoreIndex.render(store))
        .startsWith("# checkout store\n\n1 capabilities and 1 facts")
        .contains("- [e" + "checkout](echeckout/spec.md): 1 facts: 1 entity");
  }
}
