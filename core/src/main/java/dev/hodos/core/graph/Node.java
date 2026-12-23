package dev.hodos.core.graph;

public record Node(CanonicalId id, NodeKind kind, String layer, Span span) {}
