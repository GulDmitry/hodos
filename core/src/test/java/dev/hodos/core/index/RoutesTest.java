package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class RoutesTest {

  @Test
  void taskNamingPathUnderGovernsGlobPutsThatCapabilityFirst() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "a gate reads links")
            .capability("index", "specs/index/spec.md", "links links links")
            .route("src/**", "check")
            .route("core/index/**", "index")
            .build();

    String answer = new Routes(index, 5, 3).answer("fix the links in `src/LinksGate.java`.");

    assertThat(answer)
        .isEqualTo("check#capability:check governs src/**\nindex#capability:index search\n");
  }

  @Test
  void taskNamingNoPathRanksCapabilitiesBySearchOverItsWords() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "gates read trees")
            .capability("index", "specs/index/spec.md", "the index ranks nodes")
            .capability("nav", "specs/nav/spec.md", "cases score runs")
            .route("check/**", "check")
            .build();

    String answer = new Routes(index, 5, 3).answer("ranks nodes of the trees");

    assertThat(answer).isEqualTo("index#capability:index search\ncheck#capability:check search\n");
  }

  @Test
  void wordOnlyOneRequirementHoldsRanksTheCapabilityOfItsFile() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/a/spec.md", "gates")
            .capability("index", "specs/index/spec.md", "verbs")
            .node("check#requirement:anchors", NodeKind.REQUIREMENT, "Anchors", "an anchor")
            .build();

    String answer = new Routes(index, 5, 3).answer("anchor");

    assertThat(answer).isEqualTo("check#capability:check search: check#requirement:anchors\n");
  }

  @Test
  void taskMatchingNothingGivesEmptyAnswer() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "a gate reads a tree")
            .route("check/**", "check")
            .build();

    assertThat(new Routes(index, 5, 3).answer("nav/src/Case.java")).isEmpty();
  }

  @Test
  void taskSevenCapabilitiesMatchListsOnlyTheTopFive() {
    Index index =
        new TestIndexBuilder()
            .capability("a", "specs/a/spec.md", "gates")
            .capability("b", "specs/b/spec.md", "gates")
            .capability("c", "specs/c/spec.md", "gates")
            .capability("d", "specs/d/spec.md", "gates")
            .capability("e", "specs/e/spec.md", "gates")
            .capability("f", "specs/f/spec.md", "gates")
            .capability("g", "specs/g/spec.md", "gates")
            .build();

    assertThat(new Routes(index, 5, 3).answer("gates"))
        .isEqualTo(
            """
            a#capability:a search
            b#capability:b search
            c#capability:c search
            d#capability:d search
            e#capability:e search
            """);
  }

  @Test
  void aRoutedCapabilityNamesItsThreeBestRequirementIds() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/a/spec.md", "gates")
            .node("check#requirement:a", NodeKind.REQUIREMENT, "A", "links other other")
            .node("check#requirement:b", NodeKind.REQUIREMENT, "B", "links links other")
            .node("check#requirement:c", NodeKind.REQUIREMENT, "C", "links links links")
            .node("check#requirement:d", NodeKind.REQUIREMENT, "D", "other other other")
            .build();

    assertThat(new Routes(index, 5, 3).answer("links"))
        .isEqualTo(
            "check#capability:check search: check#requirement:c check#requirement:b"
                + " check#requirement:a\n");
  }

  @Test
  void wordOfQuotesAloneNamesNoPath() {
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "gates")
            .route("**", "check")
            .build();

    assertThat(new Routes(index, 5, 3).answer("``")).isEmpty();
  }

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
}
