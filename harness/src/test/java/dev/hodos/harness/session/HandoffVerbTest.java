package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestLoopBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.ProcessRow;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class HandoffVerbTest {

  @TempDir Path repository;

  @Test
  void whenHandoffRunsWithNoLiveLoopThenExit2() {
    TestLoopBuilder loop = new TestLoopBuilder(repository);

    int exit = new CommandLine(new HandoffVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(2);
    assertThat(loop.terminal()).contains("no running hodos-loop");
  }

  @Test
  void whenWorkStillRunsThenHandoffExits1AndListsIt() throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "4242\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .running("4300 gradlew test")
            .agents("agent ABC-1 pid 4400")
            .ports(
                new TestPortsBuilder()
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "", "", 0, List.of(new ProcessRow(4242, 1, "bash", "", "")))))
                    .build());

    int exit = new CommandLine(new HandoffVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("still running:\n4300 gradlew test\nagent ABC-1 pid 4400");
  }

  @Test
  void whenHandoffGetsAMessageThenTheNextSessionOpensWithItAndTheLateMessagesAndInProgressStays()
      throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"user","timestamp":"2026-01-05T07:00:00Z","message":{"content":"build it"}}
            {"type":"queue-operation","operation":"enqueue","timestamp":"2026-01-05T07:05:00Z","content":"and the docs"}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "4242\n");
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(Map.of(), new FakeClock(Instant.EPOCH), Duration.ZERO);
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .agent(new FakeAgent(Map.of("s-1", transcript)))
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "",
                                "",
                                0,
                                List.of(
                                    new ProcessRow(4242, 1, "bash", "", ""),
                                    new ProcessRow(4243, 4242, "java", "", ""),
                                    new ProcessRow(
                                        4244, 4243, "claude --session-id s-1", "", "")))))
                    .build());

    int exit = new CommandLine(new HandoffVerb(loop.build())).execute("what next?");

    assertThat(exit).isZero();
    assertThat(repository.resolve("local/loop/pending"))
        .content()
        .startsWith("what next?")
        .endsWith("[1] and the docs");
    assertThat(programs.ran())
        .extracting(program -> String.join(" ", program.command()))
        .containsExactly("sh -c sleep 3; kill -TERM 4244")
        .noneMatch(command -> command.startsWith("backlog task edit"));
  }

  @Test
  void whenTheOwnerMayStillAnswerAQuestionThenABareHandoffExits1() throws Exception {
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"user","timestamp":"2026-01-05T07:58:00Z","message":{"content":"plan it"}}
            {"type":"assistant","timestamp":"2026-01-05T07:59:00Z","message":{"content":[{"type":"text","text":"Split it?"}]}}
            """);
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "4242\n");
    Files.writeString(repository.resolve("local/loop/session"), "s-1\n");
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .agent(new FakeAgent(Map.of("s-1", transcript)))
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "", "", 0, List.of(new ProcessRow(4242, 1, "bash", "", "")))))
                    .build());

    int exit = new CommandLine(new HandoffVerb(loop.build())).execute();

    assertThat(exit).isEqualTo(1);
    assertThat(loop.terminal()).contains("the owner may still answer the question: retry in 9 min");
  }
}
