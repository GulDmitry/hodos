package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StandardErrorProbeTest {

  @Test
  void whenStandardErrorIsAPseudoTerminalThenTheProbeSaysTerminal() throws Throwable {
    assertThat(StandardErrorProbe.isTerminal(TestDescriptorsBuilder.pseudoTerminal())).isTrue();
  }

  @Test
  void whenStandardErrorIsAPipeThenTheProbeSaysNoTerminal() throws Throwable {
    assertThat(StandardErrorProbe.isTerminal(TestDescriptorsBuilder.pipeEnd())).isFalse();
  }
}
