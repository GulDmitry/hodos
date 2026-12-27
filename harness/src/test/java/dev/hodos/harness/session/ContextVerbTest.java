package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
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
            "context=70000 grown=0 idle_min=0 running=1 launch=refuse pace=turbo handoff_at=400000"
                + " spawned=1 slots=3 handoff=stay reason=agent\n");
  }

  @Test
  void whenGrownExceedsTheHandoffNoAgentRunsAndTheTreeIsCleanThenTheLineSaysHandoffNowGrown()
      throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":10000}}}
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":120000}}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().agent(new FakeAgent(Map.of("s-1", transcript))).build());

    new ContextVerb(loop.build()).call();

    assertThat(loop.terminal()).contains("grown=110000").endsWith("handoff=now reason=grown\n");
  }

  @Test
  void whenGrownExceedsTheHandoffButAnAgentRunsThenTheLineSaysHandoffStayAgent() throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":10000}}}
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":120000}}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .agents("ABC-1")
            .ports(new TestPortsBuilder().agent(new FakeAgent(Map.of("s-1", transcript))).build());

    new ContextVerb(loop.build()).call();

    assertThat(loop.terminal()).endsWith("handoff=stay reason=agent\n");
  }

  @Test
  void whenGrownExceedsTheHandoffButTheTreeHoldsEditsThenTheLineSaysHandoffStayDirty()
      throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":10000}}}
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":120000}}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .agent(new FakeAgent(Map.of("s-1", transcript)))
                    .programs(
                        new FakeScriptedPrograms(
                            Map.of(
                                "git status --porcelain", new Outcome(0, " M a.txt\n", "", false)),
                            new FakeClock(Instant.EPOCH),
                            Duration.ZERO))
                    .build());

    new ContextVerb(loop.build()).call();

    assertThat(loop.terminal()).endsWith("handoff=stay reason=dirty\n");
  }

  @Test
  void whenOnlyBacklogFilesAreModifiedThenTheVerdictIsNotDirty() throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":10000}}}
            {"type":"assistant","message":{"content":[{"type":"text","text":"ok"}],"usage":{"input_tokens":120000}}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .agent(new FakeAgent(Map.of("s-1", transcript)))
                    .programs(
                        new FakeScriptedPrograms(
                            Map.of(
                                "git status --porcelain",
                                new Outcome(
                                    0,
                                    """
                                     M "backlog/tasks/abc-1 - one.md"
                                    ?? backlog/tasks/abc-2.md
                                    """,
                                    "",
                                    false)),
                            new FakeClock(Instant.EPOCH),
                            Duration.ZERO))
                    .build());

    new ContextVerb(loop.build()).call();

    assertThat(loop.terminal()).endsWith("handoff=now reason=grown\n");
  }
}
