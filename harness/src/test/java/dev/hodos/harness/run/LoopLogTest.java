package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeClock;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoopLogTest {

  @TempDir private Path state;

  @Test
  void whenTheLoopWritesOneStderrLineThenLoopLogHoldsItWithItsUtcTime() {
    StringWriter terminal = new StringWriter();
    Path file = state.resolve("loop.log");

    try (PrintWriter err =
        new PrintWriter(
            new LoopLog(terminal, file, new FakeClock(Instant.parse("2026-01-05T08:00:00Z"))),
            true)) {
      err.println("hodos-loop: session 1");
      err.print("hodos-loop: stopped");
    }

    assertThat(terminal).hasToString("hodos-loop: session 1\nhodos-loop: stopped\n");
    assertThat(file)
        .hasContent(
            """
            2026-01-05T08:00:00Z hodos-loop: session 1
            2026-01-05T08:00:00Z hodos-loop: stopped
            """);
  }
}
