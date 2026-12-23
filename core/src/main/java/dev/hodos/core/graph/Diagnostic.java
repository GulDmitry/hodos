package dev.hodos.core.graph;

import java.util.List;

public record Diagnostic(String code, String subject, List<Span> spans) {

  public Diagnostic {
    spans = List.copyOf(spans);
  }
}
