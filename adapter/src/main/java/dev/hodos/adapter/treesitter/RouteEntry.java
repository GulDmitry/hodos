package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.Span;
import java.util.Optional;

record RouteEntry(Span span, Optional<String> path) {}
