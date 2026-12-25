package dev.hodos.harness.wiring;

import dev.hodos.harness.config.LoopConfig;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Ports;
import dev.hodos.harness.state.StateDir;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import picocli.CommandLine.Help.Ansi;

// A context over a repository folder; out and err both go to the one writer a test reads.
public final class TestContextBuilder {

  private final Path repository;
  private Ports ports = new TestPortsBuilder().build();

  public TestContextBuilder(Path repository) {
    this.repository = repository;
  }

  public TestContextBuilder ports(Ports ports) {
    this.ports = ports;
    return this;
  }

  public TestContextBuilder state(String name, String text) throws IOException {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop").resolve(name), text);
    return this;
  }

  public Context build(StringWriter terminal) {
    return new Context(
        repository,
        ports,
        StateDir.open(repository),
        new LoopConfig(
            "ABC", "release", List.of("gate --rerun-tasks"), List.of("gate"), List.of("--verbose")),
        new Terminal(new PrintWriter(terminal), new PrintWriter(terminal), Ansi.OFF));
  }
}
