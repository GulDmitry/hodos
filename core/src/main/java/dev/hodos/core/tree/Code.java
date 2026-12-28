package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;

public record Code(String text, Span span) implements Inline {}
