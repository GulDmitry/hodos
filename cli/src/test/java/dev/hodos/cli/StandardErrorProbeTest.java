package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StandardErrorProbeTest {

  @Test
  void whenStandardErrorIsRedirectedAndStandardOutputIsATerminalThenTheProbeSaysNoTerminal() {
    assertThat(StandardErrorProbe.isTerminal()).isFalse();
  }
}
