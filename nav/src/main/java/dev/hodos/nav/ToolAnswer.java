package dev.hodos.nav;

import java.util.List;
import java.util.Optional;

record ToolAnswer(
    String text, Optional<String> refusal, List<String> opened, Optional<String> page) {

  ToolAnswer {
    opened = List.copyOf(opened);
  }

  static ToolAnswer refused(String reason) {
    return new ToolAnswer("", Optional.of(reason), List.of(), Optional.empty());
  }

  String shown() {
    return refusal.orElse(text);
  }
}
