package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Vector;
import dev.hodos.core.index.Vectors;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ArmToolsCorpusTest {

  @Test
  void firstPageIsTheIndexOnTheOwnArmAlone() {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.of("specs/check/spec.md"), 8000);

    assertThat(
            List.of(
                new ArmTools(ArmSpec.of(Arm.OWN), List.of(corpus)).firstPages(),
                new ArmTools(ArmSpec.of(Arm.FLAT), List.of(corpus)).firstPages()))
        .containsExactly(Set.of("specs/check/spec.md"), Set.of());
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "OWN | | the arm `own` reads the tree's own index, and the key `index` names none",
        "OWN | specs/README.md | the arm `own` reads the index page `specs/README.md`, which the"
            + " tree does not hold",
        "HYBRID | | the arm `hybrid` ranks by an embedding model too, and the configuration names"
            + " none"
      })
  void armWhoseTreeOrConfigurationLacksWhatItReadsFailsNamingIt(
      Arm arm, @Nullable String indexPage, String message) {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.ofNullable(indexPage), 8000);

    assertThatThrownBy(() -> new ArmTools(ArmSpec.of(arm), List.of(corpus)))
        .isInstanceOf(CaseException.class)
        .hasMessage(message);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "HYBRID | 'check#requirement:anchors-resolve requirement check:"
            + " check#requirement:anchors-resolve\n'",
        "SEARCH | 'Nothing matched. Call `route` with the task in other words, or `index` for"
            + " every requirement.\n'"
      })
  void onlyTheHybridArmSearchListsNodeMatchedOnlyByItsVector(Arm arm, String listed) {
    Corpus corpus =
        new TestCorpusBuilder(
                new TestCorpusSettings()
                    .dense(
                        new Dense(
                            new Vectors(
                                "m1",
                                new TreeMap<>(
                                    Map.of(
                                        "check#requirement:anchors-resolve",
                                        new Vector("h", List.of(1.0))))),
                            _ -> List.of(1.0),
                            10)))
            .corpus(Optional.empty(), 8000);

    ToolAnswer answer =
        new ArmTools(ArmSpec.of(arm), List.of(corpus))
            .answer(new ToolCall("c1", "search", Map.of("query", "quasar")), Set.of());

    assertThat(answer.text()).isEqualTo(listed);
  }

  @Test
  void twoLayersArmGivesTheModelOneIndexForEachLayerAndOpensAnyId() {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(Arm.TWO_LAYERS),
            List.of(
                new TestCorpusBuilder()
                    .rule("business/billing/spec.md", "billing#requirement:rule")
                    .rule("infrastructure/gateway/spec.md", "gateway#requirement:rule")
                    .corpus(Optional.empty(), 8000)));

    assertThat(tools.context(""))
        .contains("Index abc/business:\n")
        .contains("Index abc/infrastructure:\n")
        .contains("billing#requirement:rule")
        .contains("gateway#requirement:rule");
    assertThat(tools.tools()).extracting(ToolDefinition::name).containsExactly("open");
    assertThat(tools.ids()).contains("billing#requirement:rule", "gateway#requirement:rule");
  }

  @Test
  void perContextArmOverTreeWithOneStoreIsRefusedNamingIt() {
    List<Corpus> oneStore =
        List.of(
            new TestCorpusBuilder()
                .rule("business/billing/spec.md", "billing#requirement:rule")
                .corpus(Optional.empty(), 8000));

    assertThatThrownBy(() -> new ArmTools(ArmSpec.of(Arm.PER_CONTEXT), oneStore))
        .isInstanceOf(CaseException.class)
        .hasMessageContaining("`per-context`")
        .hasMessageContaining("`business/billing`");
  }
}
