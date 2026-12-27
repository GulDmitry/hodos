package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProgressTest {

  @TempDir private Path root;

  private final StringWriter err = new StringWriter();
  private final StringWriter out = new StringWriter();
  private final AtomicLong now = new AtomicLong();

  @Test
  void whenStandardErrorIsNoTerminalThenItHoldsNoProgressLine() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    InstantSource ticking = () -> Instant.ofEpochMilli(now.addAndGet(3_000));

    Hodos.commandLine(Map.of(), false, ticking)
        .setOut(new PrintWriter(out))
        .setErr(new PrintWriter(err))
        .execute("check", "--no-cache", root.toString());

    assertThat(err.toString()).doesNotContain("running gate");
    assertThat(out.toString()).contains("README.md:1");
  }

  @Test
  void whenOneRunIsPastTwoSecondsOnOneTerminalThenTheLastProgressLineIsClearedBeforeTheFindings()
      throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    InstantSource ticking = () -> Instant.ofEpochMilli(now.addAndGet(3_000));

    Hodos.commandLine(Map.of(), true, ticking)
        .setOut(new PrintWriter(out))
        .setErr(new PrintWriter(err))
        .execute("check", "--no-cache", root.toString());

    assertThat(err.toString())
        .contains("hodos: running gate links...")
        .containsPattern("(?s)running gate [a-z-]+\\.\\.\\.\\r\\u001b\\[2K[^\\r]*$");
    assertThat(out.toString()).contains("README.md:1");
  }

  @Test
  void whenTheRunIsUnderTwoSecondsThenNoProgressLineIsPrinted() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    InstantSource ticking = () -> Instant.ofEpochMilli(now.incrementAndGet());

    Hodos.commandLine(Map.of(), true, ticking)
        .setOut(new PrintWriter(out))
        .setErr(new PrintWriter(err))
        .execute("check", "--no-cache", root.toString());

    assertThat(err.toString()).doesNotContain("running gate");
  }
}
