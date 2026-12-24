package dev.hodos.core.nav;

import java.util.List;

public record Turn(String text, List<ToolCall> calls, int inputTokens, int outputTokens)
    implements Message {

  public Turn {
    calls = List.copyOf(calls);
  }
}
