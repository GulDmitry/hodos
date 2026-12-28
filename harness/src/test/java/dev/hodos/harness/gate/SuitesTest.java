package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuitesTest {

  @TempDir private Path repository;
  private final StringWriter terminal = new StringWriter();
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));

  @Test
  void whenOneSuiteIsRedThenTheNextStillRunsAndTheGateExits1() {
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(repository.resolve("gradlew") + " lint", new Outcome(1, "", "", false)),
            clock,
            Duration.ZERO);

    int exit =
        new Suites(
                new TestContextBuilder(repository)
                    .ports(new TestPortsBuilder().programs(programs).clock(clock).build())
                    .build(terminal))
            .run("Commit gate", repository, List.of("lint", "test --rerun-tasks"));

    assertThat(exit).isEqualTo(1);
    assertThat(programs.ran())
        .extracting(Program::command)
        .containsExactly(
            List.of(repository.resolve("gradlew").toString(), "lint"),
            List.of(repository.resolve("gradlew").toString(), "test", "--rerun-tasks"));
  }

  @Test
  void whenOneSuitePassesItsCeilingThenItsResultCounts() {
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(Map.of(), clock, Duration.ofSeconds(901));

    int exit =
        new Suites(
                new TestContextBuilder(repository)
                    .ports(new TestPortsBuilder().programs(programs).clock(clock).build())
                    .build(terminal))
            .run("Commit gate", repository, List.of("gate"));

    assertThat(exit).isZero();
    assertThat(terminal.toString())
        .contains("ran 901 s, past its 900 s ceiling; its result counts");
  }

  @Test
  void whenOneSuiteReachesThreeTimesItsCeilingThenItIsStoppedAndCountsRed() {
    FakeScriptedPrograms programs =
        new FakeScriptedPrograms(
            Map.of(repository.resolve("gradlew") + " gate", new Outcome(137, "", "", true)),
            clock,
            Duration.ZERO);

    int exit =
        new Suites(
                new TestContextBuilder(repository)
                    .ports(new TestPortsBuilder().programs(programs).clock(clock).build())
                    .build(terminal))
            .run("Commit gate", repository, List.of("gate"));

    assertThat(exit).isEqualTo(1);
    assertThat(programs.ran()).extracting(Program::limit).containsExactly(Duration.ofMinutes(45));
    assertThat(terminal.toString()).contains("stopped at 2700 s, three times its ceiling");
  }

  @Test
  void whenTheGateIsGreenThenItsLogGoes() {
    new Suites(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(new FakeScriptedPrograms(Map.of(), clock, Duration.ZERO))
                        .clock(clock)
                        .build())
                .build(terminal))
        .run("Commit gate", repository, List.of("gate"));

    assertThat(repository.resolve("local/loop/gate-20260105T080000Z.log")).doesNotExist();
  }

  @Test
  void whenTheGateIsRedThenTheLogStaysAndEachFailingTestWithItsFirstCauseLineIsPrinted() {
    String output =
        """
        > Task :harness:test FAILED
        FooTest > whenBarThenBaz() FAILED
            org.opentest4j.AssertionFailedError at FooTest.java:9
                at a deeper frame
        noise of a green test
        """;

    new Suites(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(
                            new FakeScriptedPrograms(
                                Map.of(
                                    repository.resolve("gradlew") + " gate",
                                    new Outcome(1, output, "", false)),
                                clock,
                                Duration.ZERO))
                        .clock(clock)
                        .build())
                .build(terminal))
        .run("Commit gate", repository, List.of("gate"));

    assertThat(repository.resolve("local/loop/gate-20260105T080000Z.log")).hasContent(output);
    assertThat(terminal.toString())
        .contains(
            """
            FooTest > whenBarThenBaz() FAILED
              org.opentest4j.AssertionFailedError at FooTest.java:9
            """)
        .doesNotContain("deeper frame", "noise", "> Task");
  }

  @Test
  void whenNoTestFailedThenWhatGradleSaysWentWrongIsPrinted() {
    new Suites(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(
                            new FakeScriptedPrograms(
                                Map.of(
                                    repository.resolve("gradlew") + " gate",
                                    new Outcome(
                                        1,
                                        """
                                        * What went wrong:

                                        Execution failed for task ':lint'.
                                        """,
                                        "",
                                        false)),
                                clock,
                                Duration.ZERO))
                        .clock(clock)
                        .build())
                .build(terminal))
        .run("Commit gate", repository, List.of("gate"));

    assertThat(terminal.toString()).contains("Execution failed for task ':lint'.");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "ABC-7 - newest ABC-3 - older | ABC-9 - open | ABC-7",
        "''                           | ABC-9 - first ABC-11 - second | ABC-9"
      })
  void whenTheGateIsRedThenTheNewestInProgressTaskElseTheFirstOpenOneGetsTheNoteAndNoTaskIsCreated(
      String inProgress, String toDo, String task) {
    FakeBoard board = new FakeBoard(Map.of("In Progress", inProgress, "To Do", toDo));

    new Suites(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(
                            new FakeScriptedPrograms(
                                Map.of(
                                    repository.resolve("gradlew") + " gate",
                                    new Outcome(1, "", "", false)),
                                clock,
                                Duration.ZERO))
                        .board(board)
                        .clock(clock)
                        .build())
                .build(terminal))
        .run("End gate", repository, List.of("gate"));

    assertThat(board.notes())
        .containsExactly(
            task
                + ": Red end gate: `./gradlew gate`; log local/loop/gate-20260105T080000Z.log\n"
                + "no failing test named in the log");
  }

  @Test
  void whenNoTaskIsOpenThenTheLogPathIsPrinted() {
    new Suites(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(
                            new FakeScriptedPrograms(
                                Map.of(
                                    repository.resolve("gradlew") + " gate",
                                    new Outcome(1, "", "", false)),
                                clock,
                                Duration.ZERO))
                        .clock(clock)
                        .build())
                .build(terminal))
        .run("End gate", repository, List.of("gate"));

    assertThat(terminal.toString())
        .contains(
            "the gate is red and no task is open; read "
                + repository.resolve("local/loop/gate-20260105T080000Z.log"));
  }
}
