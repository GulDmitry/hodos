package dev.hodos.loop.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.loop.fake.FakeClock;
import dev.hodos.loop.fake.ScriptedPrograms;
import dev.hodos.loop.fake.TestContextBuilder;
import dev.hodos.loop.fake.TestPortsBuilder;
import dev.hodos.loop.port.Outcome;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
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
    ScriptedPrograms programs =
        new ScriptedPrograms(
            Map.of(
                "git worktree list --porcelain",
                new Outcome(
                    0,
                    "worktree " + repository + "\n\nworktree " + folder.resolve("listed") + "\n",
                    "",
                    false)),
            new FakeClock(Instant.parse("2026-01-05T08:00:00Z")),
            Duration.ZERO);

    new Worktrees(
            new TestContextBuilder(repository)
                .ports(new TestPortsBuilder().programs(programs).build())
                .build(new StringWriter()))
        .prune();

    assertThat(folder.resolve("stray")).doesNotExist();
    assertThat(folder.resolve("listed")).isDirectory();
    assertThat(folder.resolve("linked")).isDirectory();
  }
}
