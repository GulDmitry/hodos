package dev.hodos.core.port;

import java.util.List;

public record Conversation(String system, List<Message> messages, List<ToolDefinition> tools) {

  public Conversation {
    messages = List.copyOf(messages);
    tools = List.copyOf(tools);
  }
}
