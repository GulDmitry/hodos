package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.index.Verb;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Variant;
import dev.hodos.core.page.Tokens;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VerbToolsTest {

  @Test
  void theToolsArmListsEveryVerbInTheServersOrder() {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(Arm.TOOLS), List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    assertThat(tools.tools())
        .extracting(ToolDefinition::name)
        .containsExactly("index", "route", "search", "open", "neighbours");
  }

  @Test
  void thePrefixedVariantNamesEachToolWithSpec() {
    ArmTools tools =
        new ArmTools(
            new ArmSpec(Arm.TOOLS, Optional.of(Variant.PREFIXED)),
            List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    assertThat(
            List.of(
                tools.tools().stream().map(ToolDefinition::name).toList(),
                tools
                    .answer(
                        new ToolCall(
                            "c1", "spec_open", Map.of("id", "check#requirement:links-resolve")),
                        Set.of())
                    .opened()))
        .containsExactly(
            List.of("spec_index", "spec_route", "spec_search", "spec_open", "spec_neighbours"),
            List.of("check#requirement:links-resolve"));
  }

  @Test
  void theDescribedExampleVariantEndsEachDescriptionWithCallOnTheTree() {
    ArmTools tools =
        new ArmTools(
            new ArmSpec(Arm.TOOLS, Optional.of(Variant.DESCRIBED_EXAMPLE)),
            List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    assertThat(tools.tools().get(3).description())
        .isEqualTo(
            Verb.OPEN.description() + " Example: open(id=\"check#requirement:anchors-resolve\").");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"TOOLS | true | false", "TOOLS+CAP_1000 | false | true"})
  void theCap1000VariantCutsAnAnswerAt1000Tokens(String written, boolean over, boolean cut) {
    String[] named = written.split("\\+");
    ArmTools tools =
        new ArmTools(
            new ArmSpec(
                Arm.valueOf(named[0]),
                Arrays.stream(named).skip(1).map(Variant::valueOf).findFirst()),
            List.of(
                new TestCorpusBuilder()
                    .page("specs/long.md", "word ".repeat(600) + "\n" + "word ".repeat(600))
                    .corpus(Optional.empty(), 8000)));

    String text =
        tools.answer(new ToolCall("c1", "open", Map.of("id", "specs/long.md")), Set.of()).text();

    assertThat(List.of(Tokens.of(text) > 1000, text.contains("\ncontinuation: ")))
        .containsExactly(over, cut);
  }

  @ParameterizedTest
  @CsvSource({"TOOLS", "MIXED"})
  void aCutAnswerOfTheToolsAndMixedArmsEndsWithTheSteeringLine(Arm arm) {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(arm),
            List.of(
                new TestCorpusBuilder()
                    .page("specs/long.md", "word ".repeat(2000) + "\n" + "word ".repeat(2000))
                    .corpus(Optional.empty(), 8000)));

    String text =
        tools.answer(new ToolCall("c1", "open", Map.of("id", "specs/long.md")), Set.of()).text();

    assertThat(text).contains("\ncontinuation: ").contains("Cut at the cap: call `open`");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "xyz | ''",
        "abc | no node has the id `check#requirement:only-here`",
        "nope | no tree is named `nope`; the trees: abc, xyz"
      })
  void theTreeArgumentVariantAnswersFromTheTreeNamed(String tree, String refusal) {
    Corpus second =
        new TestCorpusBuilder()
            .requirement(TestCorpusBuilder.SPEC, "check#requirement:only-here", "Only here", 5, 6)
            .corpus(Optional.empty(), 8000);
    ArmTools tools =
        new ArmTools(
            new ArmSpec(Arm.TOOLS, Optional.of(Variant.TREE_ARGUMENT)),
            List.of(
                new TestCorpusBuilder().corpus(Optional.empty(), 8000),
                new Corpus(
                    "xyz",
                    second.index(),
                    second.tree(),
                    second.caps(),
                    second.indexPage(),
                    second.dense())));

    ToolAnswer answer =
        tools.answer(
            new ToolCall("c1", "open", Map.of("id", "check#requirement:only-here", "tree", tree)),
            Set.of());

    assertThat(List.of(answer.refusal().orElse(""), tools.tools().get(3).parameters()))
        .containsExactly(refusal, List.of("id", "tree", "continue"));
  }

  @ParameterizedTest
  @CsvSource({"RAW", "OWN", "ORACLE"})
  void aVariantOnAnArmServingNoVerbFailsNamingIt(Arm arm) {
    Corpus corpus = new TestCorpusBuilder().corpus(Optional.of("specs/check/spec.md"), 8000);

    assertThatThrownBy(
            () -> new ArmTools(new ArmSpec(arm, Optional.of(Variant.PREFIXED)), List.of(corpus)))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "the arm `"
                + arm.label()
                + "` takes no variant, and the key `nav.arms` names `prefixed`");
  }
}
