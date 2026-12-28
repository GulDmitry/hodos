package dev.hodos.core.port;

public sealed interface Message permits Prompt, Turn, ToolResult {}
