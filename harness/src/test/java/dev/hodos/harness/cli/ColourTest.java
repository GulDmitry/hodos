package dev.hodos.harness.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Terminal;
import dev.hodos.harness.wiring.TestSettingsBuilder;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine.Help.Ansi;

class ColourTest {

  @TempDir private Path repository;
  private final StringWriter out = new StringWriter();

  @Test
  void whenForceColourIsSetOnAPipeThenTheHelpHoldsEscapes() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(
        repository.resolve("harness/loop.properties"), new TestSettingsBuilder().build());

    new LoopCommand(
            repository,
            new TestPortsBuilder().build(),
            new Terminal(
                new PrintWriter(out),
                new PrintWriter(new StringWriter()),
                Colour.of(Map.of("FORCE_COLOR", "1"))))
        .execute("--help");

    assertThat(out.toString()).contains("\u001b[");
  }

  @Test
  void whenNoColourIsSetThenTheHelpHoldsNoEscapeEvenWithForceColour() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(
        repository.resolve("harness/loop.properties"), new TestSettingsBuilder().build());

    new LoopCommand(
            repository,
            new TestPortsBuilder().build(),
            new Terminal(
                new PrintWriter(out),
                new PrintWriter(new StringWriter()),
                Colour.of(Map.of("NO_COLOR", "1", "FORCE_COLOR", "1"))))
        .execute("--help");

    assertThat(out.toString()).doesNotContain("\u001b");
  }

  @Test
  void whenTheTerminalIsDumbThenColourIsOff() {
    assertThat(Colour.of(Map.of("TERM", "dumb"))).isEqualTo(Ansi.OFF);
  }

  @Test
  void whenForceColourIsZeroThenTheTerminalDecides() {
    assertThat(Colour.of(Map.of("FORCE_COLOR", "0"))).isEqualTo(Ansi.AUTO);
  }
}
