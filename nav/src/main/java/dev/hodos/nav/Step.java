package dev.hodos.nav;

import dev.hodos.core.nav.ToolCall;
import java.util.List;

public record Step(ToolCall call, int tokens, List<String> opened, boolean refused) {

  public Step {
    opened = List.copyOf(opened);
  }
}
