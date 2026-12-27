package dev.hodos.harness.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Terminal;
import dev.hodos.harness.wiring.TestSettingsBuilder;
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

  @TempDir private Path repository;
  private final StringWriter out = new StringWriter();
  private final StringWriter err = new StringWriter();

  @ParameterizedTest
  @ValueSource(strings = {"help", "-h", "--help"})
  void whenHelpRunsThenTheTextNamesHodosLoopAndEveryVerbAndExits0(String help) throws Exception {
    int exit = new TestLoopCommandBuilder(repository, out, err).build().execute(help);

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
  void whenHelpRunsOnOneColourTerminalThenHeadingsOptionsAndExamplesAreColoured() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(
        repository.resolve("harness/loop.properties"), new TestSettingsBuilder().build());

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
  void whenHelpRunsWithoutOneColourTerminalThenItHoldsNoEscapeCode() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(
        repository.resolve("harness/loop.properties"), new TestSettingsBuilder().build());

    new LoopCommand(
            repository,
            new TestPortsBuilder().build(),
            new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF))
        .execute("--help");

    assertThat(out.toString()).doesNotContain("\u001b").contains("  -t, --tick  ");
  }

  @Test
  void whenAnUnknownModeRunsThenTwoLinesNameItAndPointToHelpAndExit2() throws Exception {
    int exit = new TestLoopCommandBuilder(repository, out, err).build().execute("bogus");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString().lines())
        .hasSize(2)
        .satisfiesExactly(
            first -> assertThat(first).startsWith("hodos-loop: unknown mode or option `bogus`"),
            second -> assertThat(second).isEqualTo("Try `hodos-loop --help`."));
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void whenAnUnknownOptionIsNearOneThenTheErrorNamesTheNearest() throws Exception {
    int exit = new TestLoopCommandBuilder(repository, out, err).build().execute("sopport");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("`sopport`", "Did you mean `support`?");
  }

  @Test
  void whenVersionRunsThenOneLineGoesToStdoutAndExit0() throws Exception {
    int exit = new TestLoopCommandBuilder(repository, out, err).build().execute("--version");

    assertThat(exit).isZero();
    assertThat(out.toString().lines()).hasSize(1).first().asString().startsWith("hodos-loop ");
    assertThat(err.toString()).isEmpty();
  }

  @Test
  void whenNoModeRunsThenUsageGoesToStderrAndExit2() throws Exception {
    int exit = new TestLoopCommandBuilder(repository, out, err).build().execute();

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).startsWith("usage: hodos-loop");
  }

  @Test
  void whenLoopPropertiesLacksOneKeyThenTheLoopExits2AndOneLineNamesTheKey() throws Exception {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(
        repository.resolve("harness/loop.properties"),
        new TestSettingsBuilder().build().replace("branch=release\n", ""));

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
  void whenOneVerbIsNotBuiltYetThenItSaysSoAndExits2() throws Exception {
    int exit = new TestLoopCommandBuilder(repository, out, err).build().execute("todo", "-i");

    assertThat(exit).isEqualTo(2);
    assertThat(err).hasToString("hodos-loop -i: not built" + System.lineSeparator());
  }

  @ParameterizedTest
  @ValueSource(strings = {"--squash", "--measure"})
  void whenSquashOrMeasureRunsBeforeItIsBuiltThenItSaysSoAndExits2(String option) throws Exception {
    int exit =
        new TestLoopCommandBuilder(repository, out, err)
            .build()
            .execute(option, option.equals("--measure") ? "ABC-1" : "main");

    assertThat(exit).isEqualTo(2);
    assertThat(err).hasToString("hodos-loop " + option + ": not built" + System.lineSeparator());
  }
}
