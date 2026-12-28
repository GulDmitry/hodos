package dev.hodos.adapter.config;

import dev.hodos.core.config.Hidden;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record HiddenKey(@Nullable List<String> cues, @Nullable List<String> files) {

  static Hidden defaults() {
    return new Hidden(
        Hidden.defaultCues(),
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

  Hidden read() {
    Hidden defaults = defaults();
    return new Hidden(
        Optional.ofNullable(cues).orElse(defaults.cues()),
        Optional.ofNullable(files).orElse(defaults.files()));
  }
}
