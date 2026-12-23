package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;

public sealed interface Block permits Heading, Table, ListItem, FencedBlock, Passage {

  Span span();
}
