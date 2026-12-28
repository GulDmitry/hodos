package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeAgent;
import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeMachine;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RefusalWatchTest {

  @TempDir private Path repository;

  @Test
  void whenBudgetIsUntilRefusedAndTranscriptEndsInLimitRefusalThenWorkIsFrozenAndSessionEnds()
      throws Exception {
    Path state = Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(state.resolve("pid"), "50\n");
    Files.writeString(state.resolve("session"), "s-1\n");
    Files.writeString(
        state.resolve("budget.json"), "{\"refused-mode\":true,\"baseline\":30,\"budget\":0}\n");
    Path transcript =
        Files.writeString(
            repository.resolve("s-1.jsonl"),
            """
            {"type":"assistant","timestamp":"2026-01-05T08:02:00Z","isApiErrorMessage":true,"message":{"content":[{"type":"text","text":"You've hit your limit"}]}}
            """);
    Path task = repository.resolve(".claude/worktrees/abc-1-loop");
    FakeRepo repo =
        FakeRepo.scripted(
            "abc123",
            "release",
            List.of(new Worktree(repository, "release"), new Worktree(task, "abc-1-loop")),
            Map.of(
                "status --porcelain",
                new Outcome(0, " M a.txt\n?? b.txt\n", "", false),
                "ls-files -z -m -o -d --exclude-standard",
                new Outcome(0, "a.txt\0b.txt\0", "", false)));
    FakeBoard board = new FakeBoard(Map.of("In Progress", "  [HIGH] ABC-1 - the loop\n"));
    FakeMachine machine =
        new FakeMachine(
            new FakeMachine.Readings(
                "",
                "",
                0,
                List.of(
                    new ProcessRow(50, 1, "bash", "", ""),
                    new ProcessRow(51, 50, "java", "", ""),
                    new ProcessRow(52, 51, "claude --session-id s-1", "", ""))));

    boolean ended =
        new RefusalWatch(
                new TestContextBuilder(repository)
                    .ports(
                        new TestPortsBuilder()
                            .agent(new FakeAgent(Map.of("s-1", transcript)))
                            .repo(repo)
                            .board(board)
                            .machine(machine)
                            .build())
                    .build(new StringWriter()))
            .check();

    assertThat(ended).isTrue();
    assertThat(state.resolve("refused")).hasContent("You've hit your limit");
    assertThat(repo.ran())
        .filteredOn(call -> call.folder().equals(task))
        .extracting(call -> String.join(" ", call.arguments()))
        .contains("add --all -- a.txt b.txt", "commit -q -m WIP: frozen at a refusal");
    assertThat(repo.ran()).allMatch(call -> call.folder().equals(task));
    assertThat(board.notes())
        .containsExactly(
            "ABC-1: Hand-off (refusal). Frozen at a refusal: You've hit your limit; WIP commits on"
                + " abc-1-loop");
    assertThat(machine.signals()).containsExactly("TERM 52");
  }
}
