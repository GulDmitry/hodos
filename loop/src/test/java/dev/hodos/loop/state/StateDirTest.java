package dev.hodos.loop.state;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.loop.fake.TestLauncherBuilder;
import dev.hodos.loop.fake.TestLauncherBuilder.Ran;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// The launcher and the question guard read the folder StateDir keeps, so their cases are pinned
// here.
class StateDirTest {

  @TempDir Path repository;

  @Test
  void whenTheStateFolderIsAbsentThenItIsCreatedUnderLocalLoopOfTheRepository() {
    StateDir state = StateDir.open(repository);

    assertThat(state.folder()).isEqualTo(repository.resolve("local/loop")).isDirectory();
  }

  @Test
  void whenTheDistributionIsMissingThenTheLauncherBuildsItWithLoopInstallDist() throws Exception {
    TestLauncherBuilder launcher = new TestLauncherBuilder(repository);

    launcher.run("hodos-loop", "", "--tick");

    assertThat(launcher.calls("gradlew")).isEqualTo("-p " + repository + " -q :loop:installDist\n");
  }

  @Test
  void whenAModeStartsThenItRunsFromACopyOfTheJarsInLocalLoopAndADeadLoopsCopyGoes()
      throws Exception {
    TestLauncherBuilder launcher =
        new TestLauncherBuilder(repository).distribution().state("lib.999999/hodos-loop.jar", "");

    Ran ran = launcher.run("hodos-loop", "", "todo", "20");

    assertThat(ran.exit()).isZero();
    assertThat(launcher.calls("fake/java"))
        .matches(
            """
            -Dhodos.loop.repository=\\S+ -cp \\S+/local/loop/lib\\.\\d+/\\* dev.hodos.loop.Main todo 20
            hodos-loop.jar
            """);
    assertThat(repository.resolve("local/loop/lib.999999")).doesNotExist();
  }

  @Test
  void whenAVerbRunsWhileALoopLivesThenItUsesThatLoopsCopy() throws Exception {
    long live = ProcessHandle.current().pid();
    TestLauncherBuilder launcher =
        new TestLauncherBuilder(repository)
            .distribution()
            .state("pid", live + "\n")
            .state("lib." + live + "/hodos-loop.jar", "");

    launcher.run("hodos-loop", "", "--tick");

    assertThat(launcher.calls("fake/java"))
        .contains(
            "-cp " + repository + "/local/loop/lib." + live + "/* dev.hodos.loop.Main --tick\n");
  }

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
}
