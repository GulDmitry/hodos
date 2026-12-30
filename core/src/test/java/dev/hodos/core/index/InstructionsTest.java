package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InstructionsTest {

  @Test
  void theFirst512CharactersOfTheInstructionsEndOnSentence() {
    String instructions =
        new Instructions("a tree named at length " + "x".repeat(200))
            .of(new TestIndexBuilder().capabilities(3, "Holds the gates.").build());

    assertThat(instructions.substring(0, 512)).containsPattern("\\.\n\nCapabilities:\n");
  }

  @Test
  void instructionsOfTreeWithFortyCapabilitiesStayUnder2000Characters() {
    String instructions =
        new Instructions("hodos")
            .of(
                new TestIndexBuilder()
                    .capabilities(
                        40, "Holds what a gate reads, what it reports and how a finding is cut.")
                    .build());

    assertThat(instructions)
        .hasSizeLessThanOrEqualTo(2000)
        .endsWith(" more: `route` finds the one a task touches.\n");
  }

  @Test
  void treeOfTwoCapabilitiesListsBothAfterThePreambleAndLeavesOutItsRequirements() {
    String instructions =
        new Instructions("shop")
            .of(
                new TestIndexBuilder()
                    .capabilities(2, "Holds the cart.")
                    .requirement("specs/check/spec.md", "Hold", 3, "The cart holds orders.")
                    .build());

    assertThat(instructions.substring(instructions.indexOf("Capabilities:\n")))
        .isEqualTo("Capabilities:\n- c1: Holds the cart.\n- c2: Holds the cart.\n");
  }

  @Test
  void instructionsCutAtTheirBudgetCountTheCapabilitiesLeftOut() {
    String instructions =
        new Instructions("hodos")
            .of(
                new TestIndexBuilder()
                    .capabilities(
                        40, "Holds what a gate reads, what it reports and how a finding is cut.")
                    .build());

    assertThat(instructions).contains("\n- and 20 more: `route`");
  }

  @Test
  void entryLineSendsTheAgentToTheSpecificationsRouteAndOpenTools() {
    assertThat(new Instructions("shop").entryLine())
        .isEqualTo(
            "Before changing code, read the specification `shop` through its MCP tools: `route`"
                + " names what a task touches, `open` reads it.\n");
  }

  @Test
  void capabilityLineEndingExactlyAtTheBudgetIsListed() {
    String instructions =
        new Instructions("shop")
            .of(new TestIndexBuilder().capabilities(1, "x".repeat(1530)).build());

    assertThat(instructions).doesNotContain(" more: `route`").endsWith("x\n");
  }

  @Test
  void capabilityLineOneCharacterOverTheBudgetIsLeftOut() {
    String instructions =
        new Instructions("shop")
            .of(new TestIndexBuilder().capabilities(1, "x".repeat(1531)).build());

    assertThat(instructions).contains("- and 1 more: `route`");
  }
}
