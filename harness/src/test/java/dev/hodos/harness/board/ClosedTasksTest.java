package dev.hodos.harness.board;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClosedTasksTest {

  @TempDir private Path repository;

  @Test
  void whenOneTaskIsDoneThenItsFileGoesInOneCommitAndOneStubOfTheHighestIdEverUsedStays()
      throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-3 - three.md"), "---\nstatus: Done\n---\n");
    Files.writeString(
        repository.resolve("backlog/tasks/abc-4 - four.md"), "---\nstatus: To Do\n---\n");
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(
                "git log --all --name-only --format= -- backlog",
                new Outcome(0, "backlog/tasks/abc-9 - nine.md\n", "", false),
                "git diff --cached --quiet -- backlog/tasks/abc-3 - three.md backlog/archive/tasks",
                new Outcome(1, "", "", false)),
            new FakeClock(Instant.EPOCH),
            Duration.ZERO);

    Closure closure =
        new ClosedTasks(
                new TestLoopBuilder(repository)
                    .ports(new TestPortsBuilder().programs(programs).build())
                    .build()
                    .context())
            .close();

    assertThat(closure).isEqualTo(new Closure(List.of("ABC-3"), Optional.empty()));
    assertThat(repository.resolve("backlog/archive/tasks/abc-9 - closed.md"))
        .content()
        .contains("id: ABC-9", "status: Done");
    assertThat(programs.ran())
        .extracting(program -> String.join(" ", program.command()))
        .contains(
            "git rm -q -- backlog/tasks/abc-3 - three.md",
            "git commit -q -m ABC-3 closed: the task file goes, its facts live in their homes --"
                + " backlog/tasks/abc-3 - three.md backlog/archive/tasks");
  }

  @Test
  void whenOneDoneTaskHoldsUncommittedEditsThenTheEndIsRefusedNamingIt() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-3 - three.md"), "---\nstatus: Done\n---\n");
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(
                "git rm -q -- backlog/tasks/abc-3 - three.md",
                new Outcome(
                    1,
                    "",
                    "error: 'backlog/tasks/abc-3 - three.md' has local modifications",
                    false)),
            new FakeClock(Instant.EPOCH),
            Duration.ZERO);

    Closure closure =
        new ClosedTasks(
                new TestLoopBuilder(repository)
                    .ports(new TestPortsBuilder().programs(programs).build())
                    .build()
                    .context())
            .close();

    assertThat(closure.ids()).containsExactly("ABC-3");
    assertThat(closure.failure())
        .hasValueSatisfying(text -> assertThat(text).contains("local modifications"));
    assertThat(programs.ran())
        .extracting(program -> String.join(" ", program.command()))
        .noneMatch(command -> command.startsWith("git commit"));
  }
}
