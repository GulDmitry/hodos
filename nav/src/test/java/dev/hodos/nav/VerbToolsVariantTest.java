package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Variant;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class VerbToolsVariantTest {

  @Test
  void theMixedArmListsTheRawToolsBesideTheVerbs() {
    ArmTools tools =
        new ArmTools(
            ArmSpec.of(Arm.MIXED), List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    assertThat(
            List.of(
                tools.tools().stream().map(ToolDefinition::name).collect(Collectors.joining(" ")),
                List.of(
                    tools
                        .answer(
                            new ToolCall("c1", "read", Map.of("path", "specs/check/spec.md")),
                            Set.of())
                        .refusal()
                        .isEmpty(),
                    tools
                        .answer(
                            new ToolCall(
                                "c2", "open", Map.of("id", "check#requirement:links-resolve")),
                            Set.of())
                        .refusal()
                        .isEmpty())))
        .containsExactly("grep read index route search open neighbours", List.of(true, true));
  }

  @Test
  void theInstructedVariantPutsTheServerInstructionsBeforeTheTask() {
    ArmTools tools =
        new ArmTools(
            new ArmSpec(Arm.TOOLS, Optional.of(Variant.INSTRUCTED)),
            List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    assertThat(tools.context("")).startsWith("`abc` is a specification served read-only.");
  }

  @Test
  void theOpenManyVariantOpensThreeIdsInOneHop() {
    ArmTools tools =
        new ArmTools(
            new ArmSpec(Arm.TOOLS, Optional.of(Variant.OPEN_MANY)),
            List.of(
                new TestCorpusBuilder()
                    .requirement(
                        TestCorpusBuilder.SPEC, "check#requirement:heading", "Heading", 1, 1)
                    .corpus(Optional.empty(), 8000)));

    ToolAnswer answer =
        tools.answer(
            new ToolCall(
                "c1",
                "open",
                Map.of(
                    "id",
                    "check#requirement:links-resolve, check#requirement:anchors-resolve,"
                        + " check#requirement:heading")),
            Set.of());

    assertThat(answer.opened())
        .containsExactly(
            "check#requirement:links-resolve",
            "check#requirement:anchors-resolve",
            "check#requirement:heading");
    assertThat(answer.text()).contains("Links resolve", "Anchors resolve", "# check Specification");
  }

  @Test
  void thePlainVariantServesNoIndexToolAndOpensOneIdEachCall() {
    ArmTools tools =
        new ArmTools(
            new ArmSpec(Arm.TOOLS, Optional.of(Variant.PLAIN)),
            List.of(new TestCorpusBuilder().corpus(Optional.empty(), 8000)));

    ToolAnswer answer =
        tools.answer(
            new ToolCall(
                "c1",
                "open",
                Map.of("id", "check#requirement:links-resolve,check#requirement:anchors-resolve")),
            Set.of());

    assertThat(tools.tools().stream().map(ToolDefinition::name)).doesNotContain("index");
    assertThat(answer.refusal()).isPresent();
  }
}
