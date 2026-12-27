package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.port.Outcome;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StartupCommitGuardTest {

  @TempDir private Path repository;

  @Test
  void whenTheStagedDiffHoldsOneTermThenTheCommitIsRefusedNamingFileAndTerm() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .stage("notes/plan.md", "visit Zebra today\n")
            .run("git commit -m \"plan\"");

    assertThat(outcome.exit()).isEqualTo(2);
    assertThat(outcome.error()).contains("notes/plan.md: zebra");
  }

  @Test
  void whenOneCleanCommitHasStagedPathsThenItPasses() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .stage("notes/plan.md", "visit the lake\n")
            .run("git commit -m \"plan\"");

    assertThat(outcome.exit()).isZero();
  }

  @Test
  void whenTheCommandIsNotOneCommitThenOneStagedTermPasses() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .stage("notes/plan.md", "visit zebra\n")
            .run("git status");

    assertThat(outcome.exit()).isZero();
  }

  @Test
  void whenOneCommitUsesAllAndOneTrackedFileHoldsOneTermUnstagedThenItIsRefused() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .track("notes/plan.md", "lake\n")
            .edit("notes/plan.md", "zebra\n")
            .run("git commit -am \"plan\"");

    assertThat(outcome.exit()).isEqualTo(2);
    assertThat(outcome.error()).contains("notes/plan.md: zebra");
  }

  @Test
  void whenOneCommitUsesLongAllThenAnUnstagedTermIsRefused() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .track("notes/plan.md", "lake\n")
            .edit("notes/plan.md", "zebra\n")
            .run("git commit --all -m plan");

    assertThat(outcome.exit()).isEqualTo(2);
  }

  @Test
  void whenOneCommitNamesOnePathspecThenItsUnstagedTermIsRefused() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .track("notes/plan.md", "lake\n")
            .edit("notes/plan.md", "zebra\n")
            .run("git commit -m plan notes/plan.md");

    assertThat(outcome.exit()).isEqualTo(2);
    assertThat(outcome.error()).contains("notes/plan.md: zebra");
  }

  @Test
  void whenTheMessageOfDashEmHoldsOneTermThenTheCommitIsRefused() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .stage("notes/plan.md", "lake\n")
            .run("git commit -m \"visit the ZEBRA\"");

    assertThat(outcome.exit()).isEqualTo(2);
    assertThat(outcome.error()).contains("commit message: zebra");
  }

  @Test
  void whenOneHeredocMessageHoldsOneTermThenTheCommitIsRefused() {
    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .stage("notes/plan.md", "lake\n")
            .run("git commit -m \"$(cat <<'EOF'\nplan\n\nzebra herd\nEOF\n)\"");

    assertThat(outcome.exit()).isEqualTo(2);
  }

  @Test
  void whenTheMessageFileOfDashEfHoldsOneTermThenTheCommitIsRefused() throws Exception {
    Files.writeString(repository.resolve("message.txt"), "plan\nzebra\n");

    Outcome outcome =
        new TestCommitGuardBuilder(repository)
            .stage("notes/plan.md", "lake\n")
            .run("git commit -F message.txt");

    assertThat(outcome.exit()).isEqualTo(2);
    assertThat(outcome.error()).contains("commit message: zebra");
  }
}
