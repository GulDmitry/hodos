package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RoutesStoresTest {

  @Test
  void routeOverTwoStoresNamesTheStoreOfEachCapability() {
    Index index =
        new TestIndexBuilder()
            .capability("cart", "business/ordering/cart/spec.md", "a cart holds items")
            .capability("api", "infrastructure/shop/api/spec.md", "an api serves carts items items")
            .build();

    String answer = new Routes(index, 5, 3).answer("items");

    assertThat(answer.lines())
        .containsExactly(
            "api#capability:api search in infrastructure/shop",
            "cart#capability:cart search in business/ordering");
  }

  @Test
  void routeOverTwoStoresListsEachStoreTogetherByItsBestCapability() {
    Index index =
        new TestIndexBuilder()
            .capability("top", "business/shop/top/spec.md", "items items items")
            .capability("low", "business/shop/low/spec.md", "items other other other other other")
            .capability("mid", "infrastructure/api/mid/spec.md", "items items other")
            .build();

    String answer = new Routes(index, 5, 3).answer("items");

    assertThat(answer.lines())
        .containsExactly(
            "top#capability:top search in business/shop",
            "low#capability:low search in business/shop",
            "mid#capability:mid search in infrastructure/api");
  }

  @Test
  void capabilityOutsideAnyStoreRanksOnItsOwnScoreAmongStores() {
    Index index =
        new TestIndexBuilder()
            .capability("one", "specs/one/spec.md", "items items items")
            .capability("two", "specs/two/spec.md", "items other other other other other")
            .capability("mid", "business/shop/mid/spec.md", "items items other")
            .capability(
                "far",
                "infrastructure/api/far/spec.md",
                "items other other other other other other other other")
            .build();

    String answer = new Routes(index, 5, 3).answer("items");

    assertThat(answer.lines())
        .containsExactly(
            "one#capability:one search",
            "mid#capability:mid search in business/shop",
            "two#capability:two search",
            "far#capability:far search in infrastructure/api");
  }

  @Test
  void capabilityInOneStoreNamesNoStore() {
    Index index =
        new TestIndexBuilder()
            .capability("cart", "business/shop/cart/spec.md", "items")
            .capability("plain", "specs/plain/spec.md", "items")
            .build();

    assertThat(new Routes(index, 5, 3).answer("items"))
        .isEqualTo("cart#capability:cart search\nplain#capability:plain search\n");
  }

  @Test
  void requirementInAnotherStoreFolderDoesNotMakeTwoStores() {
    Index index =
        new TestIndexBuilder()
            .capability("cart", "business/shop/cart/spec.md", "items")
            .requirement("infrastructure/api/gate/spec.md", "Gate", 3, "a gate")
            .build();

    assertThat(new Routes(index, 5, 3).answer("items")).isEqualTo("cart#capability:cart search\n");
  }

  @Test
  void requirementsOfEqualScoreComeInFileOrderNotNameOrder() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "gates")
            .requirement("specs/check/spec.md", "Zeta", 3, "a zeta")
            .requirement("specs/check/spec.md", "Alpha", 15, "an alpha")
            .build();

    assertThat(new Routes(index, 5, 3).answer("gates"))
        .isEqualTo(
            "check#capability:check search: check#requirement:zeta check#requirement:alpha\n");
  }
}
