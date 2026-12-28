package dev.hodos.core.graph;

import java.util.Optional;

public record Scope(String id, Optional<String> parent, boolean exports, String alias) {}
