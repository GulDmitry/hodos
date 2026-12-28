package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine.Help.Ansi;

class ColourPolicyTest {

  @Test
  void whenNoColourIsEmptyThenColourFollowsTheTerminal() {
    assertThat(ColourPolicy.of(Map.of("NO_COLOR", ""), ColourChoice.AUTO).ansi())
        .isEqualTo(Ansi.AUTO);
  }

  @Test
  void whenNoColourAndForceColourAreBothSetThenNoEscapeIsPrinted() {
    assertThat(
            ColourPolicy.of(Map.of("NO_COLOR", "1", "FORCE_COLOR", "1"), ColourChoice.AUTO).ansi())
        .isEqualTo(Ansi.OFF);
  }

  @Test
  void whenTheFlagIsAlwaysThenEscapesArePrintedUnderNoColour() {
    assertThat(ColourPolicy.of(Map.of("NO_COLOR", "1"), ColourChoice.ALWAYS).ansi())
        .isEqualTo(Ansi.ON);
  }

  @Test
  void whenTheFlagIsNeverThenNoEscapeIsPrintedUnderForceColour() {
    assertThat(ColourPolicy.of(Map.of("FORCE_COLOR", "1"), ColourChoice.NEVER).ansi())
        .isEqualTo(Ansi.OFF);
  }

  @Test
  void whenTermIsDumbThenNoEscapeIsPrinted() {
    assertThat(ColourPolicy.of(Map.of("TERM", "dumb"), ColourChoice.AUTO).ansi())
        .isEqualTo(Ansi.OFF);
  }

  @ParameterizedTest
  @CsvSource({"FORCE_COLOR", "CLICOLOR_FORCE"})
  void whenOneForceVariableIsSetThenColourIsOn(String variable) {
    assertThat(ColourPolicy.of(Map.of(variable, "1"), ColourChoice.AUTO).ansi()).isEqualTo(Ansi.ON);
  }

  @Test
  void whenNothingIsSetThenColourFollowsTheTerminal() {
    assertThat(ColourPolicy.of(Map.of(), ColourChoice.AUTO).ansi()).isEqualTo(Ansi.AUTO);
  }
}
