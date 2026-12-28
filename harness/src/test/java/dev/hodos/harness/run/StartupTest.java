package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeUsage;
import dev.hodos.harness.fake.TestCodexbarBuilder;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StartupTest {

  @Nested
  class Start {

    @TempDir private Path repository;

    @Test
    void whenTheBranchIsNotReleaseThenExit2BeforeAnyStateIsWritten() {
      StringWriter terminal = new StringWriter();

      int exit =
          new Startup(
                  new TestContextBuilder(repository)
                      .ports(new TestPortsBuilder().repo(new FakeRepo("abc123", "main")).build())
                      .build(terminal))
              .open(Invocation.parse(List.of("todo", "20", "ship it")).orElseThrow());

      assertThat(exit).isEqualTo(2);
      assertThat(terminal).hasToString("hodos-loop: not on release\n");
      assertThat(repository.resolve("local/loop")).isEmptyDirectory();
    }

    @Test
    void whenOneLoopStartsThenStartIsTheLastGreenCommitGateTheBudgetOpensAndSettingsNameTheGuard()
        throws Exception {
      Files.createDirectories(repository.resolve("local/loop"));
      Files.writeString(repository.resolve("local/loop/commit-gated"), "c0ffee\n");
      Files.createDirectories(repository.resolve("harness/prompts"));
      Files.writeString(repository.resolve("harness/prompts/todo.md"), "TODO\n");
      Files.writeString(repository.resolve("harness/prompts/handoff.md"), "HANDOFF\n");

      int exit =
          new Startup(
                  new TestContextBuilder(repository)
                      .ports(
                          new TestPortsBuilder()
                              .usage(new FakeUsage(Optional.of(new TestCodexbarBuilder().build())))
                              .build())
                      .build(new StringWriter()))
              .open(Invocation.parse(List.of("todo", "20", "turbo", "ship it")).orElseThrow());

      assertThat(exit).isZero();
      assertThat(repository.resolve("local/loop/start")).hasContent("c0ffee\n");
      assertThat(repository.resolve("local/loop/pace")).hasContent("turbo\n");
      assertThat(repository.resolve("local/loop/pending")).hasContent("ship it");
      assertThat(repository.resolve("local/loop/budget.json")).content().contains("\"budget\":20");
      assertThat(repository.resolve("local/loop/settings.json"))
          .content()
          .contains(
              "\"command\":\"" + repository.resolve("harness/bin/question-guard") + "\"",
              "\"matcher\":\"Bash\"",
              "\"command\":\"" + repository.resolve("harness/bin/commit-guard") + "\"",
              "\"matcher\":\"Agent\"",
              "\"command\":\"" + repository.resolve("harness/bin/model-route-guard") + "\"");
      assertThat(repository.resolve("local/loop/prompt.md")).content().contains("TODO", "HANDOFF");
    }

    @Test
    void whenOneLoopRestartsThenItKeepsStartPaceAndBudget() throws Exception {
      Path state = Files.createDirectories(repository.resolve("local/loop"));
      Files.writeString(state.resolve("restarting"), "");
      Files.writeString(state.resolve("start"), "0ld5tart\n");
      Files.writeString(state.resolve("pace"), "turbo\n");
      Files.writeString(state.resolve("budget.json"), "{\"baseline\":30,\"budget\":5}\n");
      Files.createDirectories(repository.resolve("harness/prompts"));
      Files.writeString(repository.resolve("harness/prompts/todo.md"), "TODO\n");
      Files.writeString(repository.resolve("harness/prompts/handoff.md"), "HANDOFF\n");

      int exit =
          new Startup(new TestContextBuilder(repository).build(new StringWriter()))
              .open(Invocation.parse(List.of("todo", "20")).orElseThrow());

      assertThat(exit).isZero();
      assertThat(state.resolve("start")).hasContent("0ld5tart\n");
      assertThat(state.resolve("pace")).hasContent("turbo\n");
      assertThat(state.resolve("budget.json")).hasContent("{\"baseline\":30,\"budget\":5}\n");
      assertThat(state.resolve("restarting")).doesNotExist();
    }
  }

  @Nested
  class CommitGuard {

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
    void whenOneCommitRedirectsItsOutputThenAnUnstagedTermPasses() {
      Outcome outcome =
          new TestCommitGuardBuilder(repository)
              .track("notes/plan.md", "lake\n")
              .edit("notes/plan.md", "zebra\n")
              .stage("notes/other.md", "lake\n")
              .run("git commit -q -m plan 2>/dev/null > out.log");

      assertThat(outcome.exit()).isZero();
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
}
