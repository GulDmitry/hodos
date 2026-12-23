package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;

public sealed interface Inline permits Text, Code, Link {

  Span span();
}
