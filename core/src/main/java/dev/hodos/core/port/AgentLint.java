package dev.hodos.core.port;

import java.util.List;
import java.util.Optional;

/**
 * A linter of the files an agent loads first, run once over a tree's root. Its answer names the
 * linter, the version that ran and its diagnostics; no version means no linter was found, or it was
 * stopped at its time limit (then {@code stopped}), and then no diagnostic. A diagnostic's path is
 * from the tree's root with {@code /} between its parts; an error is what the linter itself fails
 * on, anything else it reports is not.
 */
@FunctionalInterface
public interface AgentLint {

  Answer run();

  record Answer(
      String linter, Optional<String> version, List<Diagnostic> diagnostics, boolean stopped) {

    public Answer {
      diagnostics = List.copyOf(diagnostics);
    }

    public Answer(String linter, Optional<String> version, List<Diagnostic> diagnostics) {
      this(linter, version, diagnostics, false);
    }
  }

  record Diagnostic(String path, int line, String rule, String message, boolean error) {}
}
