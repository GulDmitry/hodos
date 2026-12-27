package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.index.GeneratedSummary;
import dev.hodos.core.index.Open;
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
import org.junit.jupiter.api.Test;

class ArmToolsVariantTest {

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
    assertThatThrownBy(
            () -> new ArmTools(new ArmSpec(Arm.SEARCH, Optional.of(Variant.IDS)), List.of(corpus)))
        .hasMessage(
            "the variant `ids` shapes the index of the arm `flat` alone, and the key `nav.arms`"
                + " names `search`");
  }

  @Test
  void concernVariantGivesTheLinesOfTheIdsTheFileNames() {
    ArmTools tools =
        new TestCorpusBuilder(
                new TestCorpusSettings()
                    .concerns(
                        Set.of("check#requirement:links-resolve", "check#requirement:gates-read")))
            .requirement(TestCorpusBuilder.SPEC, "check#requirement:gates-read", "Gates read", 5, 6)
            .flatArm(Variant.CONCERN);

    assertThat(tools.context("").lines())
        .extracting(line -> line.substring(0, line.indexOf(' ')))
        .containsExactly("check#requirement:gates-read", "check#requirement:links-resolve");
  }

  @Test
  void concernFileNamingAnIdNoNodeCarriesStopsTheBenchNamingIt() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(new TestCorpusSettings().concerns(Set.of("check#requirement:nope")));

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
                new TestCorpusSettings()
                    .generated(
                        List.of(GeneratedSummary.of(id, source, "Open when a link breaks."))))
            .flatArm(Variant.GENERATED);

    assertThat(tools.context("")).contains(id + " Open when a link breaks.\n");
  }
}
