package dev.hodos.core.port;

import java.util.List;

public record Turn(
    String text,
    List<ToolCall> calls,
    int inputTokens,
    int outputTokens,
    int cacheWritten,
    int cacheRead)
    implements Message {

  public Turn {
    calls = List.copyOf(calls);
  }

  public Turn(String text, List<ToolCall> calls, int inputTokens, int outputTokens) {
    this(text, calls, inputTokens, outputTokens, 0, 0);
  }

  public Usage usage() {
    return new Usage(inputTokens, outputTokens, cacheWritten, cacheRead);
  }
}
