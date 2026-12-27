package dev.hodos.core.config;

import java.util.List;

public record Hidden(List<String> cues, List<String> files) {

  public Hidden {
    cues = List.copyOf(cues);
    files = List.copyOf(files);
  }

  public static List<String> defaultCues() {
    return List.of(
        "ignore|disregard|forget instruction|instructions|rules|prompt",
        "hide|conceal|reveal|tell user|reviewer|human",
        "secretly|silently",
        "run|execute command|shell|script|curl",
        "send|upload|post|exfiltrate"
            + " secret|secrets|key|keys|token|tokens|password|credentials");
  }
}
