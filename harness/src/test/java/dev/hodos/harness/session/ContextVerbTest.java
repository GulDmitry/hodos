package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ContextVerbTest {

  @TempDir private Path repository;

  @Test
  void whenNoLoopSessionHasOneTranscriptThenContextExits2NamingThePath() {
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new ContextVerb(loop.build()).call();

    assertThat(exit).isEqualTo(2);
    assertThat(loop.terminal())
        .contains(
            "no transcript of the loop's session",
            repository.resolve("local/loop/session").toString());
  }

  @Test
  void whenTheLoopSessionHasOneTranscriptThenContextPrintsItsContextThePaceTheHandoffAndTheSlots()
      throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":70000}}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    Files.writeString(repository.resolve("local/loop/pace"), "turbo\n");
    Files.writeString(repository.resolve("local/loop/slots"), "3\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .agents("ABC-1")
            .load(550_000, 1)
            .ports(new TestPortsBuilder().agent(new FakeAgent(Map.of("s-1", transcript))).build());

    int exit = new ContextVerb(loop.build()).call();

    assertThat(exit).isZero();
    assertThat(loop.terminal())
        .isEqualTo(
            "context=70000 grown=0 idle_min=0 running=1 launch=refuse pace=turbo handoff=400000"
                + " spawned=1 slots=3\n");
  }
}
