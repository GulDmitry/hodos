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

class TickVerbTest {

  @TempDir private Path repository;

  @Test
  void whenTickRunsThenItPrintsBudgetContextAgentsAndFiveOpenTasksInAtMost15LinesAndBudgetExit()
      throws Exception {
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
            .budget("budget STOP spent 50/50", 4)
            .agents("agent 1", "agent 2", "agent 3", "agent 4", "agent 5")
            .ports(
                new TestPortsBuilder()
                    .agent(new FakeAgent(Map.of("s-1", transcript)))
                    .programs(
                        new FakeScriptedPrograms(
                            Map.of(
                                "backlog task list --plain --exclude-status Done",
                                new Outcome(
                                    0,
                                    """
                                    To Do:
                                      [HIGH] ABC-1 - one
                                      [HIGH] ABC-2 - two
                                      [LOW] ABC-3 - three
                                      [LOW] ABC-4 - four
                                      [LOW] ABC-5 - five
                                      [LOW] ABC-6 - six
                                    """,
                                    "",
                                    false)),
                            new FakeClock(Instant.EPOCH),
                            Duration.ZERO))
                    .build());

    int exit = new TickVerb(loop.build()).call();

    assertThat(exit).isEqualTo(4);
    assertThat(loop.terminal().lines())
        .hasSizeLessThanOrEqualTo(15)
        .startsWith(
            "budget STOP spent 50/50",
            "budget_exit=4",
            "context=70000 grown=0 idle_min=0 running=0 launch=allow pace=balanced handoff_at=85000"
                + " spawned=5 slots=10 handoff=stay reason=agent")
        .contains("agent 5", "  [LOW] ABC-5 - five")
        .doesNotContain("  [LOW] ABC-6 - six");
  }
}
