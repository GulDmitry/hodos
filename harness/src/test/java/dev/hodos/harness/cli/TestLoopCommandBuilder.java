package dev.hodos.harness.cli;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Terminal;
import dev.hodos.harness.wiring.TestSettingsBuilder;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import picocli.CommandLine.Help.Ansi;

final class TestLoopCommandBuilder {

  private final Path repository;
  private final StringWriter out;
  private final StringWriter err;

  TestLoopCommandBuilder(Path repository, StringWriter out, StringWriter err) {
    this.repository = repository;
    this.out = out;
    this.err = err;
  }

  LoopCommand build() {
    try {
      Files.createDirectories(repository.resolve("harness"));
      Files.writeString(
          repository.resolve("harness/loop.properties"), new TestSettingsBuilder().build());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write the loop settings of " + repository, e);
    }
    return new LoopCommand(
        repository,
        new TestPortsBuilder().build(),
        new Terminal(new PrintWriter(out), new PrintWriter(err), Ansi.OFF));
  }
}
