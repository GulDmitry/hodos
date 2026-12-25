package dev.hodos.harness.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Terminal;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine.Help.Ansi;

class LoopCommandTest {

  private final String settings =
      """
      task.prefix=ABC
      branch=release
      gate.end.suites=gate --rerun-tasks
      gate.commit.suites=gate
      session.flags=--permission-mode auto
      """;

  @TempDir Path repository;
  private final StringWriter out = new StringWriter();
  private final StringWriter err = new StringWriter();

  @ParameterizedTest
  @ValueSource(strings = {"help", "-h", "--help"})
  void whenHelpRunsThenTheTextNamesHodosLoopAndEveryVerbAndExits0(String help) throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(repository.resolve("harness/loop.properties"), settings);

    int exit =
        new LoopCommand(
                repository,
                new TestPortsBuilder().build(),
                new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF))
            .execute(help);

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains(
            "usage: hodos-loop",
            "todo",
            "support",
            "--pace",
            "--slots",
            "--free-slots",
            "--handoff",
            "--gate",
            "--commit-gate",
            "--done",
            "--context",
            "--tick",
            "--may-launch",
            "--spawn",
            "--reports",
            "--issues",
            "--limits",
            "--refused");
  }

  @Test
  void whenHelpRunsOnAColourTerminalThenHeadingsOptionsAndExamplesAreColoured() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(repository.resolve("harness/loop.properties"), settings);

    int exit =
        new LoopCommand(
                repository,
                new TestPortsBuilder().build(),
                new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.ON))
            .execute("--help");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains(
            "\u001b[1m\u001b[33musage:\u001b[39m\u001b[21m\u001b[0m hodos-loop",
            "\u001b[1m\u001b[33moptions:\u001b[39m\u001b[21m\u001b[0m",
            "  \u001b[32m-t, --tick\u001b[39m\u001b[0m  ",
            "  \u001b[36mhodos-loop todo 20\u001b[39m\u001b[0m  ");
  }

  @Test
  void whenHelpRunsWithoutAColourTerminalThenItHoldsNoEscapeCode() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(repository.resolve("harness/loop.properties"), settings);

    new LoopCommand(
            repository,
            new TestPortsBuilder().build(),
            new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF))
        .execute("--help");

    assertThat(out.toString()).doesNotContain("\u001b").contains("  -t, --tick  ");
  }

  @ParameterizedTest
  @ValueSource(strings = {"--bogus", "walk"})
  void whenAnUnknownOptionRunsThenUsageGoesToStderrAndExit2(String unknown) throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(repository.resolve("harness/loop.properties"), settings);

    int exit =
        new LoopCommand(
                repository,
                new TestPortsBuilder().build(),
                new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF))
            .execute(unknown);

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).startsWith("usage: hodos-loop");
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void whenNoModeRunsThenUsageGoesToStderrAndExit2() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(repository.resolve("harness/loop.properties"), settings);

    int exit =
        new LoopCommand(
                repository,
                new TestPortsBuilder().build(),
                new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF))
            .execute();

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).startsWith("usage: hodos-loop");
  }

  @Test
  void whenLoopPropertiesLacksAKeyThenTheLoopExits2AndOneLineNamesTheKey() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(
        repository.resolve("harness/loop.properties"), settings.replace("branch=release\n", ""));

    int exit =
        new LoopCommand(
                repository,
                new TestPortsBuilder().build(),
                new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF))
            .execute("--tick");

    assertThat(exit).isEqualTo(2);
    assertThat(err)
        .hasToString(
            "hodos-loop: harness/loop.properties lacks the key branch" + System.lineSeparator());
  }

  @Test
  void whenAVerbIsNotBuiltYetThenItSaysSoAndExits2() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(repository.resolve("harness/loop.properties"), settings);

    int exit =
        new LoopCommand(
                repository,
                new TestPortsBuilder().build(),
                new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF))
            .execute("todo", "-i");

    assertThat(exit).isEqualTo(2);
    assertThat(err).hasToString("hodos-loop -i: not built" + System.lineSeparator());
  }
}
