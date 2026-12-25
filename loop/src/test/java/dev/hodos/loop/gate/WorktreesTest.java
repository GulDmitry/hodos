package dev.hodos.loop.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.loop.fake.FakeRepo;
import dev.hodos.loop.fake.TestContextBuilder;
import dev.hodos.loop.fake.TestPortsBuilder;
import dev.hodos.loop.port.Worktree;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorktreesTest {

  @TempDir Path repository;

  @Test
  void whenAFolderUnderClaudeWorktreesIsNotAWorktreeGitListsThenItGoes() throws Exception {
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
}
