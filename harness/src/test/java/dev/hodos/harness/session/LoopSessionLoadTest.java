package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.seam.ContextLoad;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoopSessionLoadTest {

  @TempDir private Path repository;
  private final StringWriter terminal = new StringWriter();

  @Test
  void whenTheSessionLaunchedAgentsThenTheLoadIsItsGrowthAndTheOnesNotYetNotified()
      throws Exception {
    Path transcript = repository.resolve("s1.jsonl");
    Files.writeString(
        transcript,
        """
        {"type":"assistant","message":{"content":[],"usage":{"input_tokens":10,"cache_read_input_tokens":60000}}}
        {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Agent","id":"t1","input":{"run_in_background":true}},{"type":"tool_use","name":"Agent","id":"t2","input":{"run_in_background":true}}]}}
        {"type":"user","message":{"content":[{"type":"tool_result","tool_use_id":"t1","content":"agentId: a1"},{"type":"tool_result","tool_use_id":"t2","content":"agentId: a2"}]}}
        {"type":"queue-operation","content":"<task-notification><task-id>a2</task-id></task-notification>"}
        {"type":"assistant","message":{"content":[],"usage":{"input_tokens":10,"cache_read_input_tokens":90000,"cache_creation_input_tokens":5000}}}
        """);
    Context context =
        new TestContextBuilder(repository)
            .ports(new TestPortsBuilder().agent(new FakeAgent(Map.of("s1", transcript))).build())
            .build(terminal);
    context.state().write("session", "s1\n");

    assertThat(new LoopSessionLoad(context).load()).contains(new ContextLoad(35_000, 1));
  }

  @Test
  void whenAnAgentWithOnlyAnInterimNoticeIsStoppedThenItRunsNoLonger() throws Exception {
    Path transcript = repository.resolve("s1.jsonl");
    Files.writeString(
        transcript,
        """
        {"type":"assistant","message":{"content":[{"type":"tool_use","name":"Agent","id":"t1","input":{"run_in_background":true}}]}}
        {"type":"user","message":{"content":[{"type":"tool_result","tool_use_id":"t1","content":"agentId: a1"}]}}
        {"type":"queue-operation","content":"<task-notification><task-id>a1</task-id><summary>waiting on background work of its own</summary></task-notification>"}
        {"type":"assistant","message":{"content":[{"type":"tool_use","name":"TaskStop","id":"t2","input":{"task_id":"a1"}}]}}
        {"type":"user","message":{"content":[{"type":"tool_result","tool_use_id":"t2","content":"{\\"message\\":\\"Successfully stopped task: a1 (bench)\\",\\"task_id\\":\\"a1\\"}"}]}}
        """);
    Context context =
        new TestContextBuilder(repository)
            .ports(new TestPortsBuilder().agent(new FakeAgent(Map.of("s1", transcript))).build())
            .build(terminal);
    context.state().write("session", "s1\n");

    assertThat(new LoopSessionLoad(context).load()).contains(new ContextLoad(0, 0));
  }

  @Test
  void whenNoSessionIsNamedThenThereIsNoLoad() {
    assertThat(new LoopSessionLoad(new TestContextBuilder(repository).build(terminal)).load())
        .isEmpty();
  }
}
