package dev.hodos.core.port;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public record ToolCall(String id, String tool, Map<String, String> arguments) {

  public ToolCall {
    arguments = Collections.unmodifiableSortedMap(new TreeMap<>(arguments));
  }
}
