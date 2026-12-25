package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.agent.IssuesVerb;
import dev.hodos.harness.fake.FakePrograms;
import dev.hodos.harness.fake.TestLoopBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.verb.Loop;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class IssuesVerbTest {

  @TempDir Path repository;

  @Test
  void whenIssuesRunsThenOneLinePerOpenIssue() {
    FakePrograms programs =
        new FakePrograms(
            new Outcome(
                0,
                "#3 The loop stops https://example.org/issues/3\n#5 A typo https://example.org/issues/5\n",
                "",
                false));
    TestLoopBuilder builder =
        new TestLoopBuilder(repository)
            .ports(new TestPortsBuilder().programs(programs).build())
            .realWork();
    Loop loop = builder.build();

    int exit = new CommandLine(new IssuesVerb(loop)).execute();

    assertThat(exit).isZero();
    assertThat(builder.terminal().lines())
        .containsExactly(
            "#3 The loop stops https://example.org/issues/3",
            "#5 A typo https://example.org/issues/5");
    assertThat(programs.ran().getFirst().command()).startsWith("gh", "issue", "list");
  }
}
