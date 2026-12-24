package dev.hodos.core.nav;

public sealed interface Message permits Prompt, Turn, ToolResult {}
