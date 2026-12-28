package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;

public record IndexEdge(
    String from, EdgeKind kind, String to, Span span, String text, boolean resolved) {}
