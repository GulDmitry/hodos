package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StandardErrorProbeTest {

  @Test
  void whenStandardErrorIsOnePseudoTerminalThenTheProbeSaysTerminal() throws Throwable {
    assertThat(StandardErrorProbe.isTerminal(TestDescriptorsBuilder.pseudoTerminal())).isTrue();
  }

  @Test
  void whenStandardErrorIsOnePipeThenTheProbeSaysNoTerminal() throws Throwable {
    assertThat(StandardErrorProbe.isTerminal(TestDescriptorsBuilder.pipeEnd())).isFalse();
  }
}
