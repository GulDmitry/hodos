package dev.hodos.harness.agent;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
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
    TestFinishedAgentBuilder agent =
        new TestFinishedAgentBuilder(repository).done("./gradlew :harness:test");
    Loop loop = agent.build();

    new CommandLine(new ReportsVerb(loop)).execute();
    new CommandLine(new ReportsVerb(loop)).execute();

    assertThat(agent.board().notes())
        .containsExactly(
            "ABC-7: Report: branch=abc-7-loop commits=1a2b3c4 Add the loop"
                + " done=./gradlew :harness:test exit=0");
    assertThat(agent.programs().ran().getFirst().command())
        .containsExactly("sh", "-c", "./gradlew :harness:test");
    assertThat(agent.programs().ran().getFirst().directory()).isEqualTo(agent.tree());
  }

  @Test
  void whenNoDoneCommandWasGivenThenTheNoteSaysDoneNone() throws Exception {
    TestFinishedAgentBuilder agent = new TestFinishedAgentBuilder(repository);

    new CommandLine(new ReportsVerb(agent.build())).execute();

    assertThat(agent.board().notes())
        .containsExactly(
            "ABC-7: Report: branch=abc-7-loop commits=1a2b3c4 Add the loop done=none exit=none");
    assertThat(agent.programs().ran()).isEmpty();
  }
}
