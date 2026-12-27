package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.index.IndexNode;
import dev.hodos.core.nav.CaseException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StoreArmTest {

  @ParameterizedTest
  @CsvSource({"ONE_INDEX,1", "TWO_LAYERS,2", "PER_CONTEXT,3"})
  void threeArmsCompileOneTwoAndThreeIndexesHoldingEveryRequirementOfTheTree(
      StoreArm arm, int indexes) {
    Corpus whole =
        new TestCorpusBuilder()
            .rule("business/billing/spec.md", "billing#requirement:rule")
            .rule("business/claims/spec.md", "claims#requirement:rule")
            .rule("infrastructure/gateway/spec.md", "gateway#requirement:rule")
            .corpus(Optional.empty(), 8000);

    List<Corpus> compiled = arm.indexes(whole);

    assertThat(compiled).hasSize(indexes);
    assertThat(
            compiled.stream().flatMap(corpus -> corpus.index().nodes().stream()).map(IndexNode::id))
        .contains(
            "billing#requirement:rule", "claims#requirement:rule", "gateway#requirement:rule");
  }

  @ParameterizedTest
  @CsvSource({
    "TWO_LAYERS,business,billing#requirement:rule claims#requirement:rule",
    "TWO_LAYERS,infrastructure,gateway#requirement:rule",
    "PER_CONTEXT,business/billing,billing#requirement:rule",
    "PER_CONTEXT,business/claims,claims#requirement:rule"
  })
  void eachIndexOfAnArmHoldsOnlyTheRequirementsOfItsOwnStores(
      StoreArm arm, String name, String ids) {
    Corpus whole =
        new TestCorpusBuilder()
            .rule("business/billing/spec.md", "billing#requirement:rule")
            .rule("business/claims/spec.md", "claims#requirement:rule")
            .rule("infrastructure/gateway/spec.md", "gateway#requirement:rule")
            .corpus(Optional.empty(), 8000);

    Corpus held =
        arm.indexes(whole).stream()
            .filter(corpus -> corpus.name().endsWith("/" + name))
            .findFirst()
            .orElseThrow();

    assertThat(held.index().nodes().stream().map(IndexNode::id))
        .filteredOn(id -> id.contains("#requirement:"))
        .containsExactlyInAnyOrder(ids.split(" "));
  }

  @Test
  void armOverOneTreeWithOneStoreIsRefusedNamingIt() {
    Corpus whole =
        new TestCorpusBuilder()
            .rule("business/billing/spec.md", "billing#requirement:rule")
            .corpus(Optional.empty(), 8000);

    assertThatThrownBy(() -> StoreArm.TWO_LAYERS.indexes(whole))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "the arm `two-layers` compares stores, and the tree holds one: `business/billing`");
  }

  @Test
  void twoStoresOfOneLayerAreRefusedByTheLayerArmNamingTheLayer() {
    Corpus whole =
        new TestCorpusBuilder()
            .rule("business/billing/spec.md", "billing#requirement:rule")
            .rule("business/claims/spec.md", "claims#requirement:rule")
            .corpus(Optional.empty(), 8000);

    assertThatThrownBy(() -> StoreArm.TWO_LAYERS.indexes(whole))
        .hasMessageContaining("splits by layer, and the tree holds one: `business`");
  }
}
