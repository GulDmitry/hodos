package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class RoutesTest {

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

  @Test
  void treeWithNoCapabilityRanksItsDocumentsWithTheirBestNodeIds() {
    Index index =
        new TestIndexBuilder()
            .node("low#document:low", NodeKind.DOCUMENT, "docs/low.md", 1, "other")
            .node("low#section:a", NodeKind.SECTION, "docs/low.md", 3, "gates")
            .node("top#document:top", NodeKind.DOCUMENT, "docs/top.md", 1, "other")
            .node("top#section:a", NodeKind.SECTION, "docs/top.md", 3, "gates gates gates")
            .node("top#section:b", NodeKind.SECTION, "docs/top.md", 3, "gates gates")
            .node("none#document:none", NodeKind.DOCUMENT, "docs/none.md", 1, "zebra")
            .build();

    assertThat(new Routes(index, 5, 3).answer("gates"))
        .isEqualTo(
            """
            top#document:top search: top#section:a top#section:b
            low#document:low search: low#section:a
            """);
  }

  @Test
  void documentWithNodesOfLowerIdScoringHigherNamesTheHigherScoringNodeFirst() {
    Index index =
        new TestIndexBuilder()
            .node("doc#document:doc", NodeKind.DOCUMENT, "docs/doc.md", 1, "other")
            .node("doc#section:a", NodeKind.SECTION, "docs/doc.md", 3, "gates")
            .node("doc#section:b", NodeKind.SECTION, "docs/doc.md", 6, "gates gates gates")
            .build();

    assertThat(new Routes(index, 5, 3).answer("gates"))
        .isEqualTo("doc#document:doc search: doc#section:b doc#section:a\n");
  }

  @Test
  void documentListedAfterItsSectionsIsStillTheNodeThatNamesTheFile() {
    Index index =
        new TestIndexBuilder()
            .node("a#section:a", NodeKind.SECTION, "docs/doc.md", 3, "gates")
            .node("b#document:b", NodeKind.DOCUMENT, "docs/doc.md", 1, "other")
            .build();

    assertThat(new Routes(index, 5, 3).answer("gates"))
        .isEqualTo("b#document:b search: a#section:a\n");
  }

  @Nested
  class Ranking {

    @Test
    void taskNamingPathUnderGovernsGlobPutsThatCapabilityFirst() {
      Index index =
          new TestRoutesBuilder(
                  new TestIndexBuilder()
                      .capability("check", "specs/check/spec.md", "a gate reads links")
                      .capability("index", "specs/index/spec.md", "links links links"))
              .route("src/**", "check")
              .route("core/index/**", "index")
              .build();

      String answer = new Routes(index, 5, 3).answer("fix the links in `src/LinksGate.src`.");

      assertThat(answer)
          .isEqualTo("check#capability:check governs src/**\nindex#capability:index search\n");
    }

    @Test
    void taskNamingNoPathRanksCapabilitiesBySearchOverItsWords() {
      Index index =
          new TestRoutesBuilder(
                  new TestIndexBuilder()
                      .capability("check", "specs/check/spec.md", "gates read trees")
                      .capability("index", "specs/index/spec.md", "the index ranks nodes")
                      .capability("nav", "specs/nav/spec.md", "cases score runs"))
              .route("check/**", "check")
              .build();

      String answer = new Routes(index, 5, 3).answer("ranks nodes of the trees");

      assertThat(answer)
          .isEqualTo("index#capability:index search\ncheck#capability:check search\n");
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
          new TestRoutesBuilder(
                  new TestIndexBuilder()
                      .capability("check", "specs/check/spec.md", "a gate reads a tree"))
              .route("check/**", "check")
              .build();

      assertThat(new Routes(index, 5, 3).answer("nav/src/Case.src")).isEmpty();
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
          new TestRoutesBuilder(
                  new TestIndexBuilder().capability("check", "specs/check/spec.md", "gates"))
              .route("**", "check")
              .build();

      assertThat(new Routes(index, 5, 3).answer("``")).isEmpty();
    }
  }

  @Nested
  class Stores {

    @Test
    void routeOverTwoStoresNamesTheStoreOfEachCapability() {
      Index index =
          new TestIndexBuilder()
              .capability("cart", "business/ordering/cart/spec.md", "a cart holds items")
              .capability(
                  "api", "infrastructure/shop/api/spec.md", "an api serves carts items items")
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

      assertThat(new Routes(index, 5, 3).answer("items"))
          .isEqualTo("cart#capability:cart search\n");
    }
  }

  @Nested
  class WhatTheWindowKeeps {

    @Test
    void capabilityNamedByPathStaysInTheAnswerWhenNoWordOfTheTaskHitsIt() {
      Index index =
          new TestRoutesBuilder(
                  new TestIndexBuilder()
                      .capability("check", "specs/check/spec.md", "zebra")
                      .capability("index", "specs/index/spec.md", "links links links"))
              .route("src/**", "check")
              .build();

      String answer = new Routes(index, 5, 3).answer("fix the links in `src/LinksGate.src`.");

      assertThat(answer)
          .isEqualTo("check#capability:check governs src/**\nindex#capability:index search\n");
    }

    @Test
    void requirementHitRanksTheCapabilityOfItsFileEvenWhenRequirementIdSortsBeforeIt() {
      Index index =
          new TestIndexBuilder()
              .capability("zeta", "specs/a/spec.md", "gates")
              .node("check#requirement:anchors", NodeKind.REQUIREMENT, "Anchors", "an anchor")
              .build();

      String answer = new Routes(index, 5, 3).answer("anchor");

      assertThat(answer).isEqualTo("zeta#capability:zeta search: check#requirement:anchors\n");
    }

    @Test
    void capabilitiesTheTaskNamesByPathDoNotCountTowardTheCapabilitiesSearchMustFind() {
      Index index =
          new TestRoutesBuilder(
                  new TestIndexBuilder()
                      .capability("check", "specs/check/spec.md", "links links links links")
                      .capability("index", "specs/index/spec.md", "links links links")
                      .capability("nav", "specs/nav/spec.md", "links"))
              .route("src/**", "check")
              .build();

      String answer = new Routes(index, 2, 3).answer("links `src/A.src`");

      assertThat(answer)
          .isEqualTo("check#capability:check governs src/**\nindex#capability:index search\n");
    }

    @Test
    void capabilitiesOfEqualScoreAreOrderedByTheirOwnIdNotByTheIdOfTheNodeThatHitFirst() {
      Index index =
          new TestIndexBuilder()
              .capability("alpha", "specs/a/spec.md", "zzz")
              .capability("beta", "specs/b/spec.md", "gates")
              .node("check#requirement:b", NodeKind.REQUIREMENT, "B", "gates")
              .build();

      String answer = new Routes(index, 1, 3).answer("gates");

      assertThat(answer).isEqualTo("alpha#capability:alpha search: check#requirement:b\n");
    }
  }
}
