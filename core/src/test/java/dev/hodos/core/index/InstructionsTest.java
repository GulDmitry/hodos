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
}
