package dev.hodos.core.port;

public record Usage(int inputTokens, int outputTokens, int cacheWritten, int cacheRead) {

  public Usage(int inputTokens, int outputTokens) {
    this(inputTokens, outputTokens, 0, 0);
  }

  public int allInput() {
    return inputTokens + cacheWritten + cacheRead;
  }
}
