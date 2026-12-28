package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.nav.Arm;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RankingsTest {

  @Test
  void requirementOnlyLinkReachesIsRankedAfterTheHitByTheNeighboursArmAndNotBySearch() {
    Rankings rankings =
        new Rankings(
            new TestCorpusBuilder()
                .link(
                    "check#requirement:links-resolve",
                    "anchors",
                    "check#requirement:anchors-resolve")
                .corpus(Optional.empty(), 8000)
                .index(),
            new FlatIndex(8000));

    assertThat(rankings.of(Arm.SEARCH).apply("tree holds"))
        .containsExactly("check#requirement:links-resolve");
    assertThat(rankings.of(Arm.NEIGHBOURS).apply("tree holds"))
        .containsExactly("check#requirement:links-resolve", "check#requirement:anchors-resolve");
  }

  @Test
  void neighboursRanksARequirementRightAfterTheHitThatLinksToItWhenSearchRanksItBelowTheNextHit() {
    Rankings rankings =
        new Rankings(
            new TestCorpusBuilder()
                .page("other.md", "# other\n\n### Requirement: Tree\nA tree SHALL hold one root.\n")
                .requirement("other.md", "other#requirement:tree-root", "tree-root", 3, 4)
                .link(
                    "check#requirement:links-resolve",
                    "anchors",
                    "check#requirement:anchors-resolve")
                .corpus(Optional.empty(), 8000)
                .index(),
            new FlatIndex(8000));

    assertThat(rankings.of(Arm.SEARCH).apply("tree holds"))
        .containsExactly("check#requirement:links-resolve", "other#requirement:tree-root");
    assertThat(rankings.of(Arm.NEIGHBOURS).apply("tree holds"))
        .containsExactly(
            "check#requirement:links-resolve",
            "check#requirement:anchors-resolve",
            "other#requirement:tree-root");
  }

  @Test
  void neighboursRanksARequirementRightAfterTheHitWhenBothNameOneCodeSymbol() {
    Rankings rankings =
        new Rankings(
            new TestCorpusBuilder()
                .page("other.md", "# other\n\n### Requirement: Tree\nA tree SHALL hold one root.\n")
                .requirement("other.md", "other#requirement:tree-root", "tree-root", 3, 4)
                .symbol("code#symbol:Anchors", "Anchors.java")
                .link("check#requirement:links-resolve", "shared", "code#symbol:Anchors")
                .link("check#requirement:anchors-resolve", "shared", "code#symbol:Anchors")
                .corpus(Optional.empty(), 8000)
                .index(),
            new FlatIndex(8000));

    assertThat(rankings.of(Arm.SEARCH).apply("tree holds"))
        .containsExactly("check#requirement:links-resolve", "other#requirement:tree-root");
    assertThat(rankings.of(Arm.NEIGHBOURS).apply("tree holds"))
        .containsExactly(
            "check#requirement:links-resolve",
            "check#requirement:anchors-resolve",
            "other#requirement:tree-root");
  }

  @Test
  void neighboursRanksARequirementRightAfterTheHitWhenOneChangeTouchesBoth() {
    Rankings rankings =
        new Rankings(
            new TestCorpusBuilder()
                .page("other.md", "# other\n\n### Requirement: Tree\nA tree SHALL hold one root.\n")
                .requirement("other.md", "other#requirement:tree-root", "tree-root", 3, 4)
                .change("changes#change:fix-anchors", "changes.md")
                .link("check#requirement:links-resolve", "shared", "changes#change:fix-anchors")
                .link("check#requirement:anchors-resolve", "shared", "changes#change:fix-anchors")
                .corpus(Optional.empty(), 8000)
                .index(),
            new FlatIndex(8000));

    assertThat(rankings.of(Arm.NEIGHBOURS).apply("tree holds"))
        .containsExactly(
            "check#requirement:links-resolve",
            "check#requirement:anchors-resolve",
            "other#requirement:tree-root");
  }

  @Test
  void neighboursDoesNotRepeatARequirementAlreadyRankedWhenTwoHitsShareASymbol() {
    Rankings rankings =
        new Rankings(
            new TestCorpusBuilder()
                .symbol("code#symbol:Anchors", "Anchors.java")
                .link("check#requirement:links-resolve", "code", "code#symbol:Anchors")
                .link("check#requirement:anchors-resolve", "code", "code#symbol:Anchors")
                .corpus(Optional.empty(), 8000)
                .index(),
            new FlatIndex(8000));

    assertThat(rankings.of(Arm.NEIGHBOURS).apply("tree holds"))
        .containsExactly("check#requirement:links-resolve", "check#requirement:anchors-resolve");
  }

  @Test
  void flatArmRanksRequirementsByTheShortlist() {
    List<String> ranked =
        new Rankings(
                new TestCorpusBuilder().corpus(Optional.empty(), 8000).index(), new FlatIndex(8000))
            .of(Arm.FLAT)
            .apply("heading of its file");

    assertThat(ranked).first().isEqualTo("check#requirement:anchors-resolve");
  }

  @Test
  void armWithNoRankingIsRefusedNamingIt() {
    Rankings rankings =
        new Rankings(
            new TestCorpusBuilder().corpus(Optional.empty(), 8000).index(), new FlatIndex(8000));

    assertThatThrownBy(() -> rankings.of(Arm.RAW)).hasMessageContaining("raw");
  }
}
