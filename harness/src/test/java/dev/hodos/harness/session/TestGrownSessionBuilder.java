package dev.hodos.harness.session;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.TestPortsBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

final class TestGrownSessionBuilder {

  private final Path repository;

  TestGrownSessionBuilder(Path repository) {
    this.repository = repository;
  }

  TestPortsBuilder ports() throws IOException {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":10000}}}
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":120000}}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    return new TestPortsBuilder().agent(new FakeAgent(Map.of("s-1", transcript)));
  }
}
