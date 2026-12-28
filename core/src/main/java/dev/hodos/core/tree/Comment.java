package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;

/** A comment a page's format hides from its reader: the text between its markers, and its lines. */
public record Comment(String text, Span span) {}
