package dev.hodos.adapter.mcp;

import java.util.Optional;

public record Binding(String host, int port, Optional<String> token) {}
