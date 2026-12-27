package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Worktree;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorktreesTest {

  @TempDir private Path repository;

  @Test
  void whenOneFolderUnderClaudeWorktreesIsNotOneWorktreeGitListsThenItGoes() throws Exception {
    Path folder = repository.resolve(".claude/worktrees");
    Files.createDirectories(folder.resolve("stray/build-logic/.gradle"));
    Files.createDirectories(folder.resolve("listed"));
    Files.createDirectories(folder.resolve("linked"));
    Files.writeString(folder.resolve("linked/.git"), "gitdir: elsewhere\n");
    FakeRepo repo =
        new FakeRepo(
            "abc123",
            "release",
            List.of(
                new Worktree(repository, "release"), new Worktree(folder.resolve("listed"), "")));

    new Worktrees(
            new TestContextBuilder(repository)
                .ports(new TestPortsBuilder().repo(repo).build())
                .build(new StringWriter()))
        .prune();

    assertThat(folder.resolve("stray")).doesNotExist();
    assertThat(folder.resolve("listed")).isDirectory();
    assertThat(folder.resolve("linked")).isDirectory();
  }

  @Test
  void whenOneRedGateLeftOneReadOnlyFolderInItsTreeThenRemoveDeletesTheWholeTree()
      throws Exception {
    Path tree = repository.resolve(".claude/worktrees/end-gate");
    Path cache = Files.createDirectories(tree.resolve("build/cache"));
    Files.writeString(cache.resolve("entry"), "x");
    assertThat(cache.toFile().setWritable(false)).isTrue();

    new Worktrees(
            new TestContextBuilder(repository)
                .ports(new TestPortsBuilder().build())
                .build(new StringWriter()))
        .remove(tree);

    assertThat(tree).doesNotExist();
  }

  @Test
  void whenOneWorktreeIsRemovedThenTheRepoSawTheForcedRemoveAndProgramsSawNoCall() {
    Path tree = repository.resolve(".claude/worktrees/one");
    FakeRepo repo = new FakeRepo("abc123", "release");
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(), new FakeClock(Instant.parse("2026-01-05T08:00:00Z")), Duration.ZERO);

    new Worktrees(
            new TestContextBuilder(repository)
                .ports(new TestPortsBuilder().programs(programs).repo(repo).build())
                .build(new StringWriter()))
        .remove(tree);

    assertThat(repo.ran())
        .containsExactly(
            new FakeRepo.Call(
                repository, List.of("worktree", "remove", "-f", "-f", tree.toString())));
    assertThat(programs.ran()).isEmpty();
  }
}
