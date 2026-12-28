package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.host.GitRepo;
import dev.hodos.harness.host.HostPrograms;
import dev.hodos.harness.host.TestGitRepoBuilder;
import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StopAllTest {

  @TempDir private Path repository;

  @Test
  void whenTheLoopStopsThenLandedTreesAndBranchesGoAndAnUnlandedOneIsNamedAsOneBlocker()
      throws Exception {
    TestGitRepoBuilder git =
        new TestGitRepoBuilder(repository)
            .branch("abc-1-slug", "a.txt", "a", "first")
            .branch("worktree-agent-1", "b.txt", "b", "second")
            .branch("abc-2-slug", "c.txt", "c", "third");
    git.git("cherry-pick", "abc-1-slug");
    git.git("cherry-pick", "worktree-agent-1");
    Files.createDirectories(repository.resolve(".claude/worktrees/stray"));
    HostPrograms programs = new HostPrograms();
    TestLoopBuilder loop =
        new TestLoopBuilder(repository)
            .ports(
                new TestPortsBuilder()
                    .programs(programs)
                    .repo(new GitRepo(programs, repository))
                    .build());

    new StopAll(loop.build()).stop();

    assertThat(git.git("branch", "--list", "abc-1-*", "worktree-agent-*")).isEmpty();
    assertThat(git.git("branch", "--list", "abc-2-*")).contains("abc-2-slug");
    assertThat(repository.resolve(".claude/worktrees/stray")).doesNotExist();
    assertThat(loop.terminal())
        .contains("hodos-loop: blocker, not removed: ")
        .contains("abc-2-slug")
        .doesNotContain("abc-1-slug");
  }
}
