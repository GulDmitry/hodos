package dev.hodos.harness.agent;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

// Agent ABC-7 finished in worktree abc-7-loop on branch abc-7-loop with one commit past base.
final class TestFinishedAgentBuilder {

  private final Path repository;
  private final Path tree;
  private final Path agent;
  private final FakeBoard board = new FakeBoard(Map.of());
  private final FakeScriptedPrograms programs =
      new FakeScriptedPrograms(
          Map.of(), new FakeClock(Instant.parse("2026-01-05T08:00:00Z")), Duration.ZERO);

  TestFinishedAgentBuilder(Path repository) throws IOException {
    this.repository = repository;
    tree = Files.createDirectories(repository.resolve(".claude/worktrees/abc-7-loop"));
    agent = Files.createDirectories(repository.resolve("local/loop/agents/ABC-7"));
    Files.writeString(agent.resolve("pid"), "300\n");
    Files.writeString(agent.resolve("worktree"), tree + "\n");
    Files.writeString(agent.resolve("base"), "f00dcafe\n");
  }

  TestFinishedAgentBuilder done(String command) throws IOException {
    Files.writeString(agent.resolve("done"), command + "\n");
    return this;
  }

  Path tree() {
    return tree;
  }

  FakeBoard board() {
    return board;
  }

  FakeScriptedPrograms programs() {
    return programs;
  }

  Loop build() {
    FakeRepo repo =
        FakeRepo.scripted(
            "abc123",
            "release",
            List.of(),
            Map.of(
                "rev-parse --abbrev-ref HEAD", new Outcome(0, "abc-7-loop\n", "", false),
                "log --format=%h %s f00dcafe..HEAD",
                    new Outcome(0, "1a2b3c4 Add the loop\n", "", false)));
    return new TestLoopBuilder(repository)
        .ports(new TestPortsBuilder().programs(programs).repo(repo).board(board).build())
        .realAgents(AgentRegistry::new)
        .build();
  }
}
