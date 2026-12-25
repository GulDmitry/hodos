package dev.hodos.loop.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.loop.fake.FakeAgent;
import dev.hodos.loop.fake.TestLoopBuilder;
import dev.hodos.loop.fake.TestPortsBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ContextVerbTest {

  @TempDir Path repository;

  @Test
  void whenNoLoopSessionHasATranscriptThenContextExits2NamingThePath() {
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new ContextVerb(loop.build()).call();

    assertThat(exit).isEqualTo(2);
    assertThat(loop.terminal())
        .contains(
            "no transcript of the loop's session",
            repository.resolve("local/loop/session").toString());
  }

  @Test
  void whenTheLoopSessionHasATranscriptThenContextPrintsItsContextLine() throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":70000}}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().agent(new FakeAgent(Map.of("s-1", transcript))).build());

    int exit = new ContextVerb(loop.build()).call();

    assertThat(exit).isZero();
    assertThat(loop.terminal()).isEqualTo("context=70000 grown=0 idle_min=0\n");
  }
}
