package dev.hodos.harness.state;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.TestLauncherBuilder;
import dev.hodos.harness.fake.TestLauncherBuilder.Ran;
import dev.hodos.harness.host.TestGitRepoBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

// The launcher and the two guards read the folder StateDir keeps, so their cases are pinned here.
class StateDirTest {

  @Nested
  class Launcher {

    @TempDir private Path repository;

    @Test
    void whenTheStateFolderIsAbsentThenItIsCreatedUnderLocalLoopOfTheRepository() {
      StateDir state = StateDir.open(repository);

      assertThat(state.folder()).isEqualTo(repository.resolve("local/loop")).isDirectory();
    }

    @Test
    void whenTheDistributionIsMissingThenTheLauncherBuildsItWithLoopInstallDist() throws Exception {
      TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

      launcher.run("hodos-loop", "", "--tick");

      assertThat(launcher.calls("gradlew"))
          .isEqualTo("-p " + repository + " -q :harness:installDist\n");
    }

    @Test
    void whenOneHarnessSourceIsNewerThanTheLastBuildThenTheLauncherRebuildsTheDistribution() {
      TestLauncherBuilder launcher = new TestLauncherBuilder(repository).distribution("Fixed.java");

      launcher.run("hodos-loop", "", "--tick");

      assertThat(launcher.calls("gradlew"))
          .isEqualTo("-p " + repository + " -q :harness:installDist\n");
    }

    @Test
    void whenTheLastBuildIsNewerThanEverySourceThenTheLauncherRunsWithoutBuilding() {
      TestLauncherBuilder launcher = new TestLauncherBuilder(repository).distribution();

      launcher.run("hodos-loop", "", "--tick");

      assertThat(launcher.calls("gradlew")).isEmpty();
    }

    @Test
    void whenOneModeStartsThenItRunsFromOneCopyOfTheJarsInLocalLoopAndOneDeadLoopsCopyGoes()
        throws Exception {
      TestLauncherBuilder launcher =
          new TestLauncherBuilder(repository).distribution().state("lib.999999/hodos-loop.jar", "");

      Ran ran = launcher.run("hodos-loop", "", "todo", "20");

      assertThat(ran.exit()).isZero();
      assertThat(launcher.calls("fake/java"))
          .matches(
              """
              -Dhodos.loop.repository=\\S+ -cp \\S+/local/loop/lib\\.\\d+/\\* dev.hodos.harness.Main todo 20
              hodos-loop.jar
              """);
      assertThat(repository.resolve("local/loop/lib.999999")).doesNotExist();
    }

    @Test
    void whenTheJvmEndsUnexpectedlyThenTheLauncherStartsItAgainAtMost3TimesIn60MinKeepingAgents() {
      TestLauncherBuilder launcher =
          new TestLauncherBuilder(repository).distribution().javaExits("1\n143\n1\n1\n");

      Ran ran = launcher.run("hodos-loop", "", "todo", "20");

      assertThat(ran.exit()).isEqualTo(1);
      assertThat(launcher.calls("fake/java").lines().filter(line -> line.endsWith("Main todo 20")))
          .hasSize(4);
      assertThat(launcher.calls("fake/java").lines().filter(line -> line.endsWith("--stop-all")))
          .hasSize(1);
      assertThat(ran.err())
          .contains("status 143; restarting, 2 of 3 in 60 min", "restart limit reached");
      assertThat(repository.resolve("local/loop/restarting")).exists();
      assertThat(repository.resolve("local/loop/loop.log")).content().contains("restart limit");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 130})
    void whenTheOwnersInterruptOrOneBudgetStopEndsItThenNoRestart(int exit) {
      TestLauncherBuilder launcher =
          new TestLauncherBuilder(repository).distribution().javaExits(exit + "\n");

      Ran ran = launcher.run("hodos-loop", "", "todo", "20");

      assertThat(ran.exit()).isEqualTo(exit);
      assertThat(launcher.calls("fake/java").lines().filter(line -> line.contains("Main ")))
          .hasSize(1);
      assertThat(repository.resolve("local/loop/restarting")).doesNotExist();
    }

    @Test
    void whenOneVerbRunsWhileOneLoopLivesThenItUsesTheDistributionAndNotThatLoopsCopy()
        throws Exception {
      long live = ProcessHandle.current().pid();
      TestLauncherBuilder launcher =
          new TestLauncherBuilder(repository)
              .distribution()
              .state("pid", live + "\n")
              .state("lib." + live + "/hodos-loop.jar", "");

      launcher.run("hodos-loop", "", "--handoff");

      assertThat(launcher.calls("fake/java"))
          .contains(
              "-cp "
                  + repository
                  + "/harness/build/install/hodos-loop/lib/* dev.hodos.harness.Main --handoff\n");
    }
  }

  @Nested
  class Hook {

    @TempDir private Path repository;

    @Test
    void whenTheHookReadsTheLoopsSessionIdThenItRefusesWithExit2() {
      TestLauncherBuilder launcher =
          new TestLauncherBuilder(repository).state("session", "abc-1\n");

      Ran ran = launcher.run("question-guard", "{\"session_id\":\"abc-1\"}");

      assertThat(ran.exit()).isEqualTo(2);
      assertThat(ran.err()).startsWith("Refused: the question dialog blocks the loop");
    }

    @Test
    void whenTheHookReadsAnotherSessionIdThenItPasses() {
      TestLauncherBuilder launcher =
          new TestLauncherBuilder(repository).state("session", "abc-1\n");

      Ran ran = launcher.run("question-guard", "{\"session_id\":\"abc-2\"}");

      assertThat(ran).isEqualTo(new Ran(0, "", ""));
    }

    @ParameterizedTest
    @CsvSource({
      "opus, general-purpose",
      "fable, general-purpose",
      "opus, ''",
      "fable, fork",
      "'', general-purpose",
      "'', ''",
      "'', fork",
      "sonnet, fork"
    })
    void whenAnAgentCallAsksTheStrongModelForWorkThatIsNotPlanningThenTheHookRefusesNamingTheRung(
        String model, String type) {
      TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

      Ran ran =
          launcher.run(
              "model-route-guard",
              "{\"tool_input\":{\"model\":\"%s\",\"subagent_type\":\"%s\"}}"
                  .formatted(model, type));

      assertThat(ran.exit()).isEqualTo(2);
      assertThat(ran.err()).startsWith("Refused:").contains("sonnet", "haiku", "Plan");
    }

    @ParameterizedTest
    @CsvSource({
      "opus, Plan",
      "fable, Plan",
      "sonnet, general-purpose",
      "haiku, general-purpose",
      "'', Explore"
    })
    void whenAnAgentCallAsksTheStrongModelToPlanOrSonnetOrHaikuForWorkThenTheHookPasses(
        String model, String type) {
      TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

      Ran ran =
          launcher.run(
              "model-route-guard",
              "{\"tool_input\":{\"model\":\"%s\",\"subagent_type\":\"%s\"}}"
                  .formatted(model, type));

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
}
