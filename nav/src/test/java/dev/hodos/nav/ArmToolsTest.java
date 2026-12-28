package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.index.Dense;
import dev.hodos.core.index.GeneratedSummary;
import dev.hodos.core.index.Open;
import dev.hodos.core.index.Vector;
import dev.hodos.core.index.Vectors;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Variant;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ArmToolsTest {

  @Nested
  class Tools {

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

      ToolAnswer answer =
          tools.answer(new ToolCall("c1", tool, Map.of(parameter, value)), Set.of());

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
              ArmSpec.of(Arm.FLAT),
              List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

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
  }

  @Nested
  class Contexts {

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {"OWN | '# Specs\n'", "ORACLE | ''"})
    void armGivesItsContextBesideTheTask(Arm arm, String context) {
      ArmTools tools =
          new ArmTools(
              ArmSpec.of(arm),
              List.of(
                  new TestCorpusBuilder()
                      .page("specs/README.md", "# Specs\n")
                      .corpus(Optional.of("specs/README.md"), 8000)));

      assertThat(tools.context("")).isEqualTo(context.translateEscapes());
    }

    @Test
    void rawArmGivesItsPagesAndTheShapeOfAnIdTakenFromOneRequirement() {
      ArmTools tools =
          new ArmTools(
              ArmSpec.of(Arm.RAW),
              List.of(new TestCorpusBuilder().corpus(Optional.of("specs/check/spec.md"), 8000)));

      assertThat(tools.context(""))
          .startsWith("specs/check/spec.md\n")
          .contains(
              "Answer with ids, never titles. A requirement's id looks like"
                  + " `check#requirement:anchors-resolve`")
          .contains("` of `specs/check/spec.md`: copy that form exactly.");
    }

    @Test
    void flatArmGivesTheFlatIndexAsItsContext() {
      ArmTools tools =
          new ArmTools(
              ArmSpec.of(Arm.FLAT),
              List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

      assertThat(tools.context(""))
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
          "SEARCH | 'Nothing matched. Call `route` with the task in other words, or `index` for"
              + " every requirement.\n'"
        })
    void onlyTheHybridArmSearchListsNodeMatchedOnlyByItsVector(Arm arm, String listed) {
      Corpus corpus =
          new TestCorpusBuilder(
                  new TestCorpusSettingsBuilder()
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

  @Nested
  class Variants {

    @Test
    void idsVariantGivesTheIdsAloneAndListsOpen() {
      ArmTools tools = new TestCorpusBuilder().flatArm(Variant.IDS);

      assertThat(tools.context("any task"))
          .isEqualTo("check#requirement:anchors-resolve\ncheck#requirement:links-resolve\n");
      assertThat(tools.tools()).extracting(ToolDefinition::name).containsExactly("open");
    }

    @Test
    void shortlistVariantGivesTheLinesRankedForTheTaskAndListsSearchAndOpen() {
      ArmTools tools = new TestCorpusBuilder().flatArm(Variant.SHORTLIST);

      assertThat(tools.context("which anchors").lines())
          .hasSize(1)
          .allSatisfy(line -> assertThat(line).startsWith("check#requirement:anchors-resolve "));
      assertThat(tools.tools()).extracting(ToolDefinition::name).containsExactly("open", "search");
    }

    @Test
    void twoLevelVariantAnswersOneCapabilitysLinesToIndexCalledWithIt() {
      ArmTools tools = new TestCorpusBuilder().capability("check").flatArm(Variant.TWO_LEVEL);

      ToolAnswer answer =
          tools.answer(new ToolCall("c1", "index", Map.of("capability", "check")), Set.of());

      assertThat(answer.text().lines())
          .allSatisfy(line -> assertThat(line).startsWith("check#requirement:"))
          .hasSize(2);
      assertThat(tools.tools()).extracting(ToolDefinition::name).containsExactly("open", "index");
    }

    @Test
    void variantOfTheIndexOnAnArmButFlatIsRefusedNamingBoth() {
      Corpus corpus = new TestCorpusBuilder().corpus(Optional.empty(), 8000);

      assertThatThrownBy(
              () -> new ArmTools(new ArmSpec(Arm.RAW, Optional.of(Variant.IDS)), List.of(corpus)))
          .isInstanceOf(CaseException.class);
      assertThatThrownBy(() ->
              new ArmTools(new ArmSpec(Arm.SEARCH, Optional.of(Variant.IDS)), List.of(corpus)))
          .hasMessage(
              "the variant `ids` shapes the index of the arm `flat` alone, and the key `nav.arms`"
                  + " names `search`");
    }

    @Test
    void concernVariantGivesTheLinesOfTheIdsTheFileNames() {
      ArmTools tools =
          new TestCorpusBuilder(
                  new TestCorpusSettingsBuilder()
                      .concerns(
                          Set.of(
                              "check#requirement:links-resolve", "check#requirement:gates-read")))
              .requirement(
                  TestCorpusBuilder.SPEC, "check#requirement:gates-read", "Gates read", 5, 6)
              .flatArm(Variant.CONCERN);

      assertThat(tools.context("").lines())
          .extracting(line -> line.substring(0, line.indexOf(' ')))
          .containsExactly("check#requirement:gates-read", "check#requirement:links-resolve");
    }

    @Test
    void concernFileNamingAnIdNoNodeCarriesStopsTheBenchNamingIt() {
      TestCorpusBuilder corpus =
          new TestCorpusBuilder(
              new TestCorpusSettingsBuilder().concerns(Set.of("check#requirement:nope")));

      assertThatThrownBy(() -> corpus.flatArm(Variant.CONCERN))
          .isInstanceOf(CaseException.class)
          .hasMessage(
              "the key `nav.concern-ids` names `check#requirement:nope`, which no node of the tree"
                  + " carries");
    }

    @Test
    void concernArmWhoseKeyNamesNoFileStopsTheBenchNamingTheKey() {
      assertThatThrownBy(() -> new TestCorpusBuilder().flatArm(Variant.CONCERN))
          .isInstanceOf(CaseException.class)
          .hasMessage(
              "the arm `flat+concern` reads the concern ids from the key `nav.concern-ids`, which"
                  + " names none");
    }

    @Test
    void generatedVariantWithNoFreshKeptLineGivesTheFlatContext() {
      ArmTools plain = new TestCorpusBuilder().flatArm(Variant.GENERATED);

      assertThat(plain.context(""))
          .isEqualTo(
              new ArmTools(
                      ArmSpec.of(Arm.FLAT),
                      List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)))
                  .context(""));
    }

    @Test
    void generatedVariantGivesOneFreshKeptLineInPlaceOfTheExtractedOne() {
      TestCorpusBuilder builder = new TestCorpusBuilder();
      String id = "check#requirement:links-resolve";
      String source = new Open(builder.tree()).answer(builder.node(id));
      ArmTools tools =
          new TestCorpusBuilder(
                  new TestCorpusSettingsBuilder()
                      .generated(
                          List.of(GeneratedSummary.of(id, source, "Open when a link breaks."))))
              .flatArm(Variant.GENERATED);

      assertThat(tools.context("")).contains(id + " Open when a link breaks.\n");
    }
  }
}
