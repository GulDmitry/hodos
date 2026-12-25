package dev.hodos.harness.agent;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AgentRegistryTest {

  @TempDir private Path repository;

  @Test
  void whenTheLoopEndsThenItsAgentsAreStoppedOneRestartKeepsThem() throws Exception {
    Files.createDirectories(repository.resolve("local/loop/agents/ABC-7"));
    Files.writeString(repository.resolve("local/loop/agents/ABC-7/pid"), "300\n");
    FakeMachine machine =
        new FakeMachine(
            new FakeMachine.Readings(
                "",
                "",
                Long.MAX_VALUE,
                List.of(
                    new ProcessRow(300, 1, "claude -p", "", ""),
                    new ProcessRow(301, 300, "java GradleWrapperMain", "", ""))));
    TestLoopBuilder builder =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().machine(machine).build())
            .realAgents(AgentRegistry::new);

    List<String> afterRestart = builder.build().agents().live();
    List<Long> stopped = builder.build().agents().stop();

    assertThat(afterRestart).containsExactly("ABC-7");
    assertThat(stopped).containsExactly(300L, 301L);
    assertThat(machine.signals())
        .containsExactly("TERM 300", "TERM 301", "CONT 300", "CONT 301", "KILL 300", "KILL 301");
  }
}
