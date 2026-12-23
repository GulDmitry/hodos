package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;

public record FencedBlock(String info, String text, Span span) implements Block {}
