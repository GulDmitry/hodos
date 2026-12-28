package dev.hodos.core.port;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class TestRunTest {

  @Test
  void reportNamesTheFailedTestsAloneInTheOrderTheyRan() {
    TestRun.Report report =
        new TestRun.Report(
            TestRun.Ending.RAN,
            List.of(
                new TestRun.Result("A#one", true),
                new TestRun.Result("A#two", false),
                new TestRun.Result("B#three", true)));

    assertThat(report.failed()).containsExactly("A#one", "B#three");
  }
}
