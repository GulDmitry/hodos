package dev.hodos.core.nav;

import java.util.List;

public record Step(
    ToolCall call, int tokens, List<String> opened, boolean refused, boolean wrongTool) {

  public Step {
    opened = List.copyOf(opened);
  }
}
