package dev.hodos.harness.state;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestLauncherBuilder;
import dev.hodos.harness.fake.TestLauncherBuilder.Ran;
import dev.hodos.harness.host.TestGitRepoBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// The launcher and the two guards read the folder StateDir keeps, so their cases are pinned here.
class StateDirHookTest {

  @TempDir private Path repository;

  @Test
  void whenTheHookReadsTheLoopsSessionIdThenItRefusesWithExit2() {
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository).state("session", "abc-1\n");

    Ran ran = launcher.run("question-guard", "{\"session_id\":\"abc-1\"}");

    assertThat(ran.exit()).isEqualTo(2);
    assertThat(ran.err()).startsWith("Refused: the question dialog blocks the loop");
  }

  @Test
  void whenTheHookReadsAnotherSessionIdThenItPasses() {
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository).state("session", "abc-1\n");

    Ran ran = launcher.run("question-guard", "{\"session_id\":\"abc-2\"}");

    assertThat(ran).isEqualTo(new Ran(0, "", ""));
  }

  @Test
  void whenOneStagedDiffHoldsOneListedTermAndAgentRunsGitCommitThenHookExits2NamingFileAndTerm()
      throws Exception {
    new TestGitRepoBuilder(repository).stage("notes/plan.md", "one line\nvisit Acme today\n");
    Files.writeString(repository.resolve("leak-terms.local.txt"), "# terms\nacme\nzeta\n");
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

    Ran ran = launcher.run("commit-guard", launcher.hookInput("git commit -m \"x\""));

    assertThat(ran.exit()).isEqualTo(2);
    assertThat(ran.err()).contains("notes/plan.md: acme");
  }

  @Test
  void whenNoListedTermMatchesTheStagedDiffThenTheHookExits0() throws Exception {
    new TestGitRepoBuilder(repository).stage("notes/plan.md", "one line\n");
    Files.writeString(repository.resolve("leak-terms.local.txt"), "acme\n");
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

    Ran ran = launcher.run("commit-guard", launcher.hookInput("git commit -m \"x\""));

    assertThat(ran).isEqualTo(new Ran(0, "", ""));
  }

  @Test
  void whenTheCommandIsNotOneGitCommitThenTheHookExits0EvenWithOneListedTermStaged()
      throws Exception {
    new TestGitRepoBuilder(repository).stage("notes/plan.md", "visit Acme\n");
    Files.writeString(repository.resolve("leak-terms.local.txt"), "acme\n");
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

    Ran ran = launcher.run("commit-guard", launcher.hookInput("git status"));

    assertThat(ran.exit()).isZero();
  }
}
