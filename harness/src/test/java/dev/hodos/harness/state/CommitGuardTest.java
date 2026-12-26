package dev.hodos.harness.state;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestGitRepoBuilder;
import dev.hodos.harness.fake.TestLauncherBuilder;
import dev.hodos.harness.fake.TestLauncherBuilder.Ran;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CommitGuardTest {

  @TempDir private Path repository;

  @Test
  void whenAStagedDiffHoldsAListedTermAndTheAgentRunsGitCommitThenTheHookExits2NamingFileAndTerm()
      throws Exception {
    new TestGitRepoBuilder(repository).stage("notes/plan.md", "one line\nvisit Acme today\n");
    Files.writeString(repository.resolve("leak-terms.local.txt"), "# terms\nacme\nzeta\n");
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

    Ran ran = launcher.run("commit-guard", input("git commit -m \"x\""));

    assertThat(ran.exit()).isEqualTo(2);
    assertThat(ran.err()).contains("notes/plan.md: acme");
  }

  @Test
  void whenNoListedTermMatchesTheStagedDiffThenTheHookExits0() throws Exception {
    new TestGitRepoBuilder(repository).stage("notes/plan.md", "one line\n");
    Files.writeString(repository.resolve("leak-terms.local.txt"), "acme\n");
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

    Ran ran = launcher.run("commit-guard", input("git commit -m \"x\""));

    assertThat(ran).isEqualTo(new Ran(0, "", ""));
  }

  @Test
  void whenTheCommandIsNotAGitCommitThenTheHookExits0EvenWithAListedTermStaged() throws Exception {
    new TestGitRepoBuilder(repository).stage("notes/plan.md", "visit Acme\n");
    Files.writeString(repository.resolve("leak-terms.local.txt"), "acme\n");
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

    Ran ran = launcher.run("commit-guard", input("git status"));

    assertThat(ran.exit()).isZero();
  }

  private String input(String command) {
    return "{\"cwd\":\"%s\",\"tool_input\":{\"command\":\"%s\"}}"
        .formatted(repository, command.replace("\"", "\\\""));
  }
}
