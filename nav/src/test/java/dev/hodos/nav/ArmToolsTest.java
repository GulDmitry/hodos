package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Vector;
import dev.hodos.core.index.Vectors;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.ToolCall;
import dev.hodos.core.nav.ToolDefinition;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ArmToolsTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "RAW | read | path | specs/secrets.md | no file of the tree is `specs/secrets.md`",
        "RAW | open | id | specs/a.md | the tool `open` is not one of this arm's: grep, read",
        "OWN | grep | text | links | the tool `grep` is not one of this arm's: open",
        "OWN | open | link | specs/a.md | no page you have read links `specs/a.md`",
        "FLAT | open | id | check#nothing | no node has the id `check#nothing`"
      })
  void callTheArmCannotAnswerIsRefusedNamingWhy(
      Arm arm, String tool, String parameter, String value, String reason) {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(arm),
            List.of(new TestCorpusBuilder().corpus(Optional.of("specs/check/spec.md"), 8000)));

    ToolAnswer answer = tools.answer(new ToolCall("c1", tool, Map.of(parameter, value)), Set.of());

    assertThat(answer).isEqualTo(ToolAnswer.refused(reason));
  }

  @Test
  void openOfNodeOpensItAndSearchOpensNothing() {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(Arm.SEARCH),
            List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    List<List<String>> opened =
        List.of(
            tools
                .answer(
                    new ToolCall("c1", "open", Map.of("id", "check#requirement:links-resolve")),
                    Set.of())
                .opened(),
            tools
                .answer(new ToolCall("c2", "search", Map.of("query", "links")), Set.of())
                .opened());

    assertThat(opened).containsExactly(List.of("check#requirement:links-resolve"), List.of());
  }

  @Test
  void cutAnswerIsContinuedByItsContinuationId() {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(Arm.FLAT), List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    ToolAnswer answer =
        tools.answer(
            new ToolCall(
                "c1", "open", Map.of("id", "check#requirement:links-resolve", "continue", "x")),
            Set.of());

    assertThat(answer.refusal()).contains("`x` is no continuation id");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "RAW | grep read",
        "OWN | open",
        "FLAT | open",
        "SEARCH | open search",
        "NEIGHBOURS | open search neighbours",
        "ORACLE | open"
      })
  void eachArmOffersItsToolsAndNoOther(Arm arm, String names) {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(arm),
            List.of(new TestCorpusBuilder().corpus(Optional.of("specs/check/spec.md"), 8000)));

    List<String> offered = tools.tools().stream().map(ToolDefinition::name).toList();

    assertThat(String.join(" ", offered)).isEqualTo(names);
  }

  @Test
  void verbToolTakesTheVerbsParametersAndContinuation() {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(Arm.NEIGHBOURS),
            List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    assertThat(tools.tools().getLast().parameters()).containsExactly("id", "edge", "continue");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "RAW | 'specs/README.md\nspecs/check/spec.md\n'",
        "OWN | '# Specs\n'",
        "ORACLE | ''"
      })
  void armGivesItsContextBesideTheTask(Arm arm, String context) {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(arm),
            List.of(
                new TestCorpusBuilder()
                    .page("specs/README.md", "# Specs\n")
                    .corpus(Optional.of("specs/README.md"), 8000)));

    assertThat(tools.context()).isEqualTo(context.translateEscapes());
  }

  @Test
  void flatArmGivesTheFlatIndexAsItsContext() {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(Arm.FLAT), List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    assertThat(tools.context())
        .startsWith("check#requirement:anchors-resolve ")
        .contains("\ncheck#requirement:links-resolve ");
  }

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
        "SEARCH | ''"
      })
  void onlyTheHybridArmSearchListsNodeMatchedOnlyByItsVector(Arm arm, String listed) {
    Corpus corpus =
        new TestCorpusBuilder()
            .dense(
                new Dense(
                    new Vectors(
                        "m1",
                        new TreeMap<>(
                            Map.of(
                                "check#requirement:anchors-resolve",
                                new Vector("h", List.of(1.0))))),
                    _ -> List.of(1.0),
                    10))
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

    assertThat(tools.context())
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
