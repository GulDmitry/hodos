package dev.hodos.harness.run;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.InstantSource;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

// The loop's standard error, line by line: each line to the terminal and, with its UTC time, to
// loop.log, which outlives the loop.
public final class LoopLog extends Writer {

  private final Writer terminal;
  private final Path file;
  private final InstantSource clock;
  private final Lock guard = new ReentrantLock();
  private String pending = "";

  public LoopLog(Writer terminal, Path file, InstantSource clock) {
    super();
    this.terminal = terminal;
    this.file = file;
    this.clock = clock;
  }

  @Override
  public void write(char[] buffer, int offset, int length) throws IOException {
    guard.lock();
    try {
      String text = pending + new String(buffer, offset, length);
      int start = 0;
      for (int end = text.indexOf('\n'); end >= 0; end = text.indexOf('\n', start)) {
        emit(text.substring(start, end));
        start = end + 1;
      }
      pending = text.substring(start);
    } finally {
      guard.unlock();
    }
  }

  @Override
  public void flush() throws IOException {
    terminal.flush();
  }

  @Override
  public void close() throws IOException {
    guard.lock();
    try {
      if (!pending.isEmpty()) {
        emit(pending);
        pending = "";
      }
      terminal.flush();
    } finally {
      guard.unlock();
    }
  }

  private void emit(String line) throws IOException {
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
  }
}
