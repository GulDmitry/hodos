package dev.hodos.core.profile;

import dev.hodos.core.graph.EdgeKind;
import java.util.List;

public record MentionRule(
    String pattern, String namespace, EdgeKind edge, boolean expand, List<String> allow) {

  public MentionRule {
    allow = List.copyOf(allow);
  }
}
