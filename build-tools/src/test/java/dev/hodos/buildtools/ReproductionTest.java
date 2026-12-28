package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReproductionTest {

  @TempDir private Path directory;

  @Test
  void aReproductionStopsAtItsTimeoutAndReportsRunsDoneAndFailures() {
    Iterator<Optional<String>> answers =
        List.of(Optional.of("flaky: expected 2 but was 3"), Optional.<String>empty()).iterator();
    Iterator<Long> ticks = List.of(0L, 1_000_000_000L, 9_000_000_000L, 10_000_000_000L).iterator();

    Reproduction.Report report =
        new Reproduction(_ -> answers.next(), ticks::next)
            .of("dev.hodos.check.LinksGateTest", 5, Duration.ofSeconds(10));

    assertThat(report).hasToString("ran 2 of 5 runs, 1 failed");
    assertThat(report.failures()).containsExactly("flaky: expected 2 but was 3");
  }

  @Test
  void aReproductionWithTimeLeftRunsEveryRun() {
    Iterator<Optional<String>> answers =
        List.of(Optional.<String>empty(), Optional.<String>empty(), Optional.<String>empty())
            .iterator();
    Iterator<Long> ticks = List.of(0L, 1L, 2L, 3L, 4L).iterator();

    Reproduction.Report report =
        new Reproduction(_ -> answers.next(), ticks::next)
            .of("dev.hodos.check.LinksGateTest", 3, Duration.ofSeconds(60));

    assertThat(report).hasToString("ran 3 of 3 runs, 0 failed");
  }

  @Test
  void aReproductionOfPassingClassThroughTheLauncherWritesItsReport() throws IOException {
    Path report = directory.resolve("report.txt");

    Reproduction.main(
        new String[] {"dev.hodos.buildtools.ChangedLinesTest", "2", "60", report.toString()});

    assertThat(report)
        .hasContent("dev.hodos.buildtools.ChangedLinesTest ran 2 of 2 runs, 0 failed");
  }

  @Test
  void aReproductionOfClassWithoutTestFailsNamingIt() {
    String report = directory.resolve("report.txt").toString();

    assertThatThrownBy(() ->
            Reproduction.main(new String[] {"dev.hodos.buildtools.Commit", "1", "60", report}))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(
            "dev.hodos.buildtools.Commit ran 1 of 1 runs, 1 failed:\n"
                + "  no test found in dev.hodos.buildtools.Commit");
  }

  @Test
  void aReproductionOfFailingClassFailsNamingEachFailure() {
    String report = directory.resolve("report.txt").toString();

    assertThatThrownBy(() ->
            Reproduction.main(
                new String[] {"dev.hodos.buildtools.FakeFlakyTest", "2", "60", report}))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(
            """
            dev.hodos.buildtools.FakeFlakyTest ran 2 of 2 runs, 2 failed:
              failsEveryRun(): java.lang.AssertionError: expected 2 but was 3
              failsEveryRun(): java.lang.AssertionError: expected 2 but was 3\
            """);
  }
}
