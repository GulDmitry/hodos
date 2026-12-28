package dev.hodos.harness.session;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

final class TestHandoffSessionBuilder {

  private final FakeScriptedPrograms programs =
      new FakeScriptedPrograms(Map.of(), new FakeClock(Instant.EPOCH), Duration.ZERO);
  private final TestLoopBuilder loop;
  private final TestPortsBuilder ports;

  TestHandoffSessionBuilder(Path repository, String transcriptText) throws IOException {
    Path transcript = Files.writeString(repository.resolve("s-1.jsonl"), transcriptText);
    loop = new TestLoopBuilder(repository);
    ports =
        new TestPortsBuilder().programs(programs).agent(new FakeAgent(Map.of("s-1", transcript)));
  }

  TestHandoffSessionBuilder processes(ProcessRow... rows) {
    ports.loopProcesses(rows);
    return this;
  }

  FakeScriptedPrograms programs() {
    return programs;
  }

  TestLoopBuilder build() throws IOException {
    return loop.state("pid", "4242\n").state("session", "s-1\n").ports(ports.build());
  }
}
