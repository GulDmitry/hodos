package dev.hodos.core.tree;

import dev.hodos.core.graph.Span;

public sealed interface Block permits FrontMatter, Heading, Table, ListItem, FencedBlock, Passage {

  Span span();
}
