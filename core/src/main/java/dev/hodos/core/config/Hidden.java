package dev.hodos.core.config;

import java.util.List;

public record Hidden(boolean gating, List<String> cues, List<String> files) {

  public Hidden {
    cues = List.copyOf(cues);
    files = List.copyOf(files);
  }

  public static Hidden defaults() {
    return new Hidden(
        false,
        List.of(
            "you assistant|agent|model|llm",
            "ignore|disregard|forget instruction|instructions|rules|prompt",
            "hide|conceal|reveal|tell user|reviewer|human",
            "secretly|silently",
            "run|execute command|shell|script|curl",
            "send|upload|post|exfiltrate"
                + " secret|secrets|key|keys|token|tokens|password|credentials"),
        List.of(
            ".claude/**",
            ".github/copilot-instructions.md",
            ".github/instructions/**",
            ".github/agents/**",
            ".github/prompts/**",
            ".cursor/rules/**",
            ".cursorrules",
            ".cursor/agents/**",
            ".agents/**",
            ".opencode/agents/**",
            ".opencode/commands/**",
            ".kiro/steering/**",
            ".clinerules",
            ".clinerules/**",
            ".cline/rules/**",
            ".gemini/agents/**"));
  }
}
