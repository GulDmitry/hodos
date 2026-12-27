package dev.hodos.adapter.structurizr;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import java.util.List;

record Collected(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {}
