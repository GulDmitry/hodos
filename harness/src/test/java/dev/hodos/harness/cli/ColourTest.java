package dev.hodos.harness.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine.Help.Ansi;

class ColourTest {

  @TempDir private Path repository;

  @Test
  void whenForceColourIsSetOnPipeThenTheHelpHoldsEscapes() throws Exception {
    String help = new TestHelpBuilder(repository).environment(Map.of("FORCE_COLOR", "1")).build();

    assertThat(help).contains("\u001b[");
  }

  @Test
  void whenNoColourIsSetThenTheHelpHoldsNoEscapeEvenWithForceColour() throws Exception {
    String help =
        new TestHelpBuilder(repository)
            .environment(Map.of("NO_COLOR", "1", "FORCE_COLOR", "1"))
            .build();

    assertThat(help).doesNotContain("\u001b");
  }

  @Test
  void whenTheTerminalIsDumbThenColourIsOff() {
    assertThat(Colour.of(Map.of("TERM", "dumb"))).isEqualTo(Ansi.OFF);
  }

  @ParameterizedTest
  @CsvSource({"FORCE_COLOR,1", "FORCE_COLOR,0", "CLICOLOR_FORCE,1"})
  void whenOneForceVariableIsSetThenColourIsOn(String variable, String value) {
    assertThat(Colour.of(Map.of(variable, value))).isEqualTo(Ansi.ON);
  }

  @Test
  void whenNoColourIsEmptyThenTheTerminalDecides() {
    assertThat(Colour.of(Map.of("NO_COLOR", ""))).isEqualTo(Ansi.AUTO);
  }

  @Test
  void whenNothingIsSetThenTheTerminalDecides() {
    assertThat(Colour.of(Map.of())).isEqualTo(Ansi.AUTO);
  }
}
