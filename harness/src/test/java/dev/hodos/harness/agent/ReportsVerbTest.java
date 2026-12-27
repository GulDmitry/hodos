package dev.hodos.harness.agent;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class ReportsVerbTest {

  @TempDir private Path repository;

  @Test
  void whenAnAgentFinishedThenReportsListsItOnce() throws Exception {
    Path agent = Files.createDirectories(repository.resolve("local/loop/agents/ABC-7"));
    Files.writeString(agent.resolve("pid"), "300\n");
    Files.writeString(agent.resolve("model"), "default\n");
    Files.writeString(agent.resolve("started"), "2026-01-05T08:00:00Z\n");
    TestLoopBuilder builder = new TestLoopBuilder(repository).realAgents(AgentRegistry::new);
    Loop loop = builder.build();

    new CommandLine(new ReportsVerb(loop)).execute();
    int exit = new CommandLine(new ReportsVerb(loop)).execute();

    assertThat(exit).isZero();
    assertThat(builder.terminal().lines())
        .containsExactly(
            "ABC-7 finished model=default started=2026-01-05T08:00:00Z report: backlog task view"
                + " ABC-7 --plain (notes); log "
                + agent.resolve("log"));
  }

  @Test
  void whenAnAgentFinishedWithOneCommitAndOneGreenDoneThenOneNoteNamesBranchCommitAndExitZero()
      throws Exception {
    Path tree = Files.createDirectories(repository.resolve(".claude/worktrees/abc-7-loop"));
    Path agent = Files.createDirectories(repository.resolve("local/loop/agents/ABC-7"));
    Files.writeString(agent.resolve("pid"), "300\n");
    Files.writeString(agent.resolve("worktree"), tree + "\n");
    Files.writeString(agent.resolve("base"), "f00dcafe\n");
    Files.writeString(agent.resolve("done"), "./gradlew :harness:test\n");
    FakeBoard board = new FakeBoard(Map.of());
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(), new FakeClock(Instant.parse("2026-01-05T08:00:00Z")), Duration.ZERO);
    FakeRepo repo =
        FakeRepo.scripted(
            "abc123",
            "release",
            List.of(),
            Map.of(
                "rev-parse --abbrev-ref HEAD", new Outcome(0, "abc-7-loop\n", "", false),
                "log --format=%h %s f00dcafe..HEAD",
                    new Outcome(0, "1a2b3c4 Add the loop\n", "", false)));
    Loop loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().programs(programs).repo(repo).board(board).build())
            .realAgents(AgentRegistry::new)
            .build();

    new CommandLine(new ReportsVerb(loop)).execute();
    new CommandLine(new ReportsVerb(loop)).execute();

    assertThat(board.notes())
        .containsExactly(
            "ABC-7: Report: branch=abc-7-loop commits=1a2b3c4 Add the loop"
                + " done=./gradlew :harness:test exit=0");
    assertThat(programs.ran().getFirst().command())
        .containsExactly("sh", "-c", "./gradlew :harness:test");
    assertThat(programs.ran().getFirst().directory()).isEqualTo(tree);
  }

  @Test
  void whenNoDoneCommandWasGivenThenTheNoteSaysDoneNone() throws Exception {
    Path tree = Files.createDirectories(repository.resolve(".claude/worktrees/abc-7-loop"));
    Path agent = Files.createDirectories(repository.resolve("local/loop/agents/ABC-7"));
    Files.writeString(agent.resolve("pid"), "300\n");
    Files.writeString(agent.resolve("worktree"), tree + "\n");
    Files.writeString(agent.resolve("base"), "f00dcafe\n");
    FakeBoard board = new FakeBoard(Map.of());
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(), new FakeClock(Instant.parse("2026-01-05T08:00:00Z")), Duration.ZERO);
    FakeRepo repo =
        FakeRepo.scripted(
            "abc123",
            "release",
            List.of(),
            Map.of(
                "rev-parse --abbrev-ref HEAD", new Outcome(0, "abc-7-loop\n", "", false),
                "log --format=%h %s f00dcafe..HEAD",
                    new Outcome(0, "1a2b3c4 Add the loop\n", "", false)));
    Loop loop =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().programs(programs).repo(repo).board(board).build())
            .realAgents(AgentRegistry::new)
            .build();

    new CommandLine(new ReportsVerb(loop)).execute();

    assertThat(board.notes())
        .containsExactly(
            "ABC-7: Report: branch=abc-7-loop commits=1a2b3c4 Add the loop done=none exit=none");
    assertThat(programs.ran()).isEmpty();
  }
}
