package dev.hodos.harness.run;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.InstantSource;

// The loop's standard error, line by line: each line to the terminal and, with its UTC time, to
// loop.log, which outlives the loop.
public final class LoopLog extends Writer {

  private final Writer terminal;
  private final Path file;
  private final InstantSource clock;
  private final StringBuilder line = new StringBuilder();

  public LoopLog(Writer terminal, Path file, InstantSource clock) {
    this.terminal = terminal;
    this.file = file;
    this.clock = clock;
  }

  @Override
  public void write(char[] buffer, int offset, int length) throws IOException {
    synchronized (lock) {
      for (int at = offset; at < offset + length; at++) {
        if (buffer[at] == '\n') {
          emit();
        } else {
          line.append(buffer[at]);
        }
      }
    }
  }

  @Override
  public void flush() throws IOException {
    terminal.flush();
  }

  @Override
  public void close() throws IOException {
    synchronized (lock) {
      if (!line.isEmpty()) {
        emit();
      }
      terminal.flush();
    }
  }

  private void emit() throws IOException {
    terminal.write(line + "\n");
    try {
      Files.writeString(
          file,
          clock.instant() + " " + line + "\n",
          StandardCharsets.UTF_8,
          StandardOpenOption.CREATE,
          StandardOpenOption.APPEND);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
    line.setLength(0);
  }
}
