package dev.hodos.harness.cli;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.verb.Terminal;
import dev.hodos.harness.wiring.TestSettingsBuilder;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

final class TestHelpBuilder {

  private final Path repository;
  private Map<String, String> environment = Map.of();

  TestHelpBuilder(Path repository) {
    this.repository = repository;
  }

  TestHelpBuilder environment(Map<String, String> given) {
    environment = given;
    return this;
  }

  String build() throws IOException {
    Files.createDirectories(repository.resolve("harness"));
    Files.writeString(
        repository.resolve("harness/loop.properties"), new TestSettingsBuilder().build());
    StringWriter out = new StringWriter();
    new LoopCommand(
            repository,
            new TestPortsBuilder().build(),
            new Terminal(
                new PrintWriter(out), new PrintWriter(new StringWriter()), Colour.of(environment)))
        .execute("--help");
    return out.toString();
  }
}
