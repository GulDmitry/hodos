package dev.hodos.harness.agent;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class SpawnVerbTest {

  @TempDir private Path repository;

  @Test
  void whenSpawnRunsThenOneHeadlessAgentStartsInTheTasksWorktreeOnBranchTaskSlugAndOutlivesIt()
      throws Exception {
    Path worktree = Files.createDirectories(repository.resolve(".claude/worktrees/abc-7-loop"));
    Path brief = Files.writeString(repository.resolve("brief.md"), "Build the loop.\n");
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pid"), "50\n");
    FakeAgent agent = new FakeAgent(Map.of());
    TestLoopBuilder builder =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .repo(
                        new FakeRepo(
                            "abc123",
                            "release",
                            List.of(
                                new Worktree(repository, "release"),
                                new Worktree(worktree, "abc-7-loop"))))
                    .agent(agent)
                    .machine(
                        new FakeMachine(
                            new FakeMachine.Readings(
                                "",
                                "",
                                Long.MAX_VALUE,
                                List.of(
                                    new ProcessRow(
                                        1,
                                        0,
                                        "claude -p",
                                        worktree.toString(),
                                        "HODOS_LOOP_PID=50")))))
                    .build())
            .realAgents(AgentRegistry::new);
    Loop loop = builder.build();

    int exit = new CommandLine(new SpawnVerb(loop)).execute("abc-7", brief.toString());

    assertThat(exit).isZero();
    assertThat(builder.terminal()).contains("ABC-7 running as pid 1", "in " + worktree + ";");
    assertThat(agent.prompts().getFirst())
        .startsWith("Build the loop.")
        .contains("backlog task edit ABC-7 --append-notes");
    assertThat(agent.headlessFlags().getFirst())
        .containsSequence("--settings", repository.resolve("local/loop/settings.json").toString());
    assertThat(loop.agents().live()).containsExactly("ABC-7");
    assertThat(loop.runningWork().stopDetached()).isEmpty();
  }

  @Test
  void whenSpawnRunsWithDoneThenTheAgentsFilesHoldDoneAndBaseAndThePromptAsksForNoShaBranchOrGate()
      throws Exception {
    Path brief = Files.writeString(repository.resolve("brief.md"), "Build the loop.\n");
    FakeAgent agent = new FakeAgent(Map.of());
    TestLoopBuilder builder =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .agent(agent)
                    .repo(
                        FakeRepo.scripted(
                            "abc123",
                            "release",
                            List.of(),
                            Map.of("rev-parse HEAD", new Outcome(0, "f00dcafe\n", "", false))))
                    .build())
            .realAgents(AgentRegistry::new);
    Loop loop = builder.build();

    int exit =
        new CommandLine(new SpawnVerb(loop))
            .execute(
                "ABC-7",
                brief.toString(),
                "--cwd",
                repository.toString(),
                "--done",
                "./gradlew :harness:test");

    Path files = repository.resolve("local/loop/agents/ABC-7");
    assertThat(exit).isZero();
    assertThat(files.resolve("done")).hasContent("./gradlew :harness:test");
    assertThat(files.resolve("base")).hasContent("f00dcafe");
    assertThat(agent.prompts().getFirst())
        .contains("OPEN QUESTIONS:")
        .doesNotContain("sha", "branch", "gate");
  }

  @Test
  void whenNoSlotIsFreeThenSpawnExits2() throws Exception {
    Files.createDirectories(repository.resolve(".claude/worktrees/abc-7-loop"));
    Path brief = Files.writeString(repository.resolve("brief.md"), "Build the loop.\n");
    FakeAgent agent = new FakeAgent(Map.of());
    TestLoopBuilder builder =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().agent(agent).build())
            .realAgents(AgentRegistry::new)
            .room(_ -> Optional.of("hodos-loop --spawn: refused, no agent slot free"));
    Loop loop = builder.build();

    int exit =
        new CommandLine(new SpawnVerb(loop))
            .execute("ABC-7", brief.toString(), "--cwd", repository.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(builder.terminal()).contains("no agent slot free");
    assertThat(agent.prompts()).isEmpty();
  }

  @Test
  void whenTheSessionsOwnBackgroundAgentsTakeTheSlotsThenSpawnExits2() throws Exception {
    Path brief = Files.writeString(repository.resolve("brief.md"), "Build the loop.\n");
    FakeAgent agent = new FakeAgent(Map.of());
    TestLoopBuilder builder =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().agent(agent).build())
            .load(0, 2)
            .room(running ->
                running < 2 ? Optional.empty() : Optional.of("refused, running=" + running));
    Loop loop = builder.build();

    int exit =
        new CommandLine(new SpawnVerb(loop))
            .execute("ABC-7", brief.toString(), "--cwd", repository.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(builder.terminal()).contains("refused, running=2");
    assertThat(agent.prompts()).isEmpty();
  }
}
