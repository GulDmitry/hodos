package dev.hodos.harness.fake;

import java.io.StringWriter;

public final class FlushCountingWriter extends StringWriter {

  private int flushes;

  @Override
  public void flush() {
    flushes++;
  }

  public int flushes() {
    return flushes;
  }
}
