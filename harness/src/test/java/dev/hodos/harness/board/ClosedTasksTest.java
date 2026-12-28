package dev.hodos.harness.board;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.gate.TestGitLoopBuilder;
import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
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
    FakeRepo repo =
        FakeRepo.scripted(
            "abc123",
            "release",
            List.of(),
            Map.of(
                "log --all --name-only --format= -- backlog",
                new Outcome(0, "backlog/tasks/abc-9 - nine.md\n", "", false),
                "diff --cached --quiet -- backlog/tasks/abc-3 - three.md backlog/archive/tasks",
                new Outcome(1, "", "", false)));

    Closure closure =
        new ClosedTasks(
                new TestLoopBuilder(repository)
                    .ports(new TestPortsBuilder().repo(repo).build())
                    .build()
                    .context())
            .close();

    assertThat(closure).isEqualTo(new Closure(List.of("ABC-3"), Optional.empty()));
    assertThat(repository.resolve("backlog/archive/tasks/abc-9 - closed.md"))
        .content()
        .contains("id: ABC-9", "status: Done");
    assertThat(repo.ran())
        .extracting(call -> String.join(" ", call.arguments()))
        .contains(
            "rm -q -- backlog/tasks/abc-3 - three.md",
            "commit -q -m ABC-3 closed: the task file goes, its facts live in their homes --"
                + " backlog/tasks/abc-3 - three.md backlog/archive/tasks");
  }

  @Test
  void whenAnOpenTaskHoldsTheHighestIdThenNoStubSharesItsId() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.createDirectories(repository.resolve("backlog/archive/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-3 - three.md"), "---\nstatus: Done\n---\n");
    Files.writeString(
        repository.resolve("backlog/tasks/abc-9 - nine.md"), "---\nstatus: To Do\n---\n");
    Files.writeString(
        repository.resolve("backlog/archive/tasks/abc-9 - closed.md"),
        "---\nid: ABC-9\ntitle: closed\nstatus: Done\n---\n");
    FakeRepo repo =
        FakeRepo.scripted(
            "abc123",
            "release",
            List.of(),
            Map.of(
                "log --all --name-only --format= -- backlog",
                new Outcome(0, "backlog/archive/tasks/abc-9 - closed.md\n", "", false)));

    new ClosedTasks(
            new TestLoopBuilder(repository)
                .ports(new TestPortsBuilder().repo(repo).build())
                .build()
                .context())
        .close();

    assertThat(repository.resolve("backlog/archive/tasks")).isEmptyDirectory();
  }

  @Test
  void whenOneDoneTaskHoldsUncommittedEditsThenTheEndIsRefusedNamingIt() throws Exception {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(
        repository.resolve("backlog/tasks/abc-3 - three.md"), "---\nstatus: Done\n---\n");
    FakeRepo repo =
        FakeRepo.scripted(
            "abc123",
            "release",
            List.of(),
            Map.of(
                "rm -q -- backlog/tasks/abc-3 - three.md",
                new Outcome(
                    1,
                    "",
                    "error: 'backlog/tasks/abc-3 - three.md' has local modifications",
                    false)));

    Closure closure =
        new ClosedTasks(
                new TestLoopBuilder(repository)
                    .ports(new TestPortsBuilder().repo(repo).build())
                    .build()
                    .context())
            .close();

    assertThat(closure.ids()).containsExactly("ABC-3");
    assertThat(closure.failure())
        .hasValueSatisfying(text -> assertThat(text).contains("local modifications"));
    assertThat(repo.ran())
        .extracting(call -> String.join(" ", call.arguments()))
        .noneMatch(command -> command.startsWith("commit"));
  }

  @Test
  void whenOneTaskClosesThenItsLandedWorktreeAndBranchGoAndAnotherTasksStay() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .track("backlog/tasks/abc-3 - three.md", "---\nstatus: Done\n---\n", "task")
            .branch("abc-3-slug", "a.txt", "a", "first")
            .branch("abc-30-other", "b.txt", "b", "second");
    git.git("cherry-pick", "abc-3-slug");
    git.git("cherry-pick", "abc-30-other");

    Closure closure =
        new ClosedTasks(new TestGitLoopBuilder(repository).build().build().context()).close();

    assertThat(closure.failure()).isEmpty();
    assertThat(git.git("branch", "--list", "abc-3-*")).isEmpty();
    assertThat(git.git("worktree", "list")).doesNotContain("abc-3-slug").contains("abc-30-other");
    assertThat(git.git("branch", "--list", "abc-30-*")).contains("abc-30-other");
  }

  @Test
  void whenOneTaskClosesWithOneCommitNotInTheCheckedOutBranchThenTheCloseIsRefusedAndNothingGoes() {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .track("backlog/tasks/abc-3 - three.md", "---\nstatus: Done\n---\n", "task")
            .branch("abc-3-slug", "a.txt", "a", "first");

    Closure closure =
        new ClosedTasks(new TestGitLoopBuilder(repository).build().build().context()).close();

    assertThat(closure.failure())
        .hasValueSatisfying(text ->
            assertThat(text)
                .contains("abc-3-slug")
                .contains(repository.resolve(".claude/worktrees/abc-3-slug").toString()));
    assertThat(git.git("branch", "--list", "abc-3-*")).contains("abc-3-slug");
    assertThat(repository.resolve("backlog/tasks/abc-3 - three.md")).exists();
  }

  @Test
  void whenOneTaskClosesWithOneUncommittedTrackedChangeInItsWorktreeThenTheCloseIsRefused()
      throws Exception {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .track("backlog/tasks/abc-3 - three.md", "---\nstatus: Done\n---\n", "task")
            .branch("abc-3-slug", "a.txt", "a", "first");
    git.git("cherry-pick", "abc-3-slug");
    Files.writeString(repository.resolve(".claude/worktrees/abc-3-slug/a.txt"), "edited");

    Closure closure =
        new ClosedTasks(new TestGitLoopBuilder(repository).build().build().context()).close();

    assertThat(closure.failure())
        .hasValueSatisfying(text -> assertThat(text).contains("uncommitted tracked changes"));
    assertThat(git.git("branch", "--list", "abc-3-*")).contains("abc-3-slug");
  }
}
