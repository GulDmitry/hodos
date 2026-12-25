package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.agent.ReportsVerb;
import dev.hodos.harness.fake.TestLoopBuilder;
import dev.hodos.harness.verb.Loop;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class ReportsVerbTest {

  @TempDir Path repository;

  @Test
  void whenAnAgentFinishedThenReportsListsItOnce() throws Exception {
    Path agent = Files.createDirectories(repository.resolve("local/loop/agents/ABC-7"));
    Files.writeString(agent.resolve("pid"), "300\n");
    Files.writeString(agent.resolve("model"), "default\n");
    Files.writeString(agent.resolve("started"), "2026-01-05T08:00:00Z\n");
    TestLoopBuilder builder = new TestLoopBuilder(repository).realWork();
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
}
