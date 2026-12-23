package dev.hodos.core.profile;

import dev.hodos.core.graph.EdgeKind;

public record MentionRule(String pattern, String namespace, EdgeKind edge, boolean expand) {}
