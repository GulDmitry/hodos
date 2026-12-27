package dev.hodos.core.port;

import java.util.List;
import java.util.Optional;

/**
 * A linter of the files an agent loads first, run once over a tree's root. Its answer names the
 * linter, the version that ran and its diagnostics; no version means no linter was found, or it was
 * stopped at its time limit (then {@code stopped}) or it failed with no report (then {@code
 * failure} names its first line of standard error), and then no diagnostic. A diagnostic's path is
 * from the tree's root with {@code /} between its parts; an error is what the linter itself fails
 * on, anything else it reports is not.
 */
@FunctionalInterface
public interface AgentLint {

  Answer run();

  record Answer(
      String linter,
      Optional<String> version,
      List<Diagnostic> diagnostics,
      boolean stopped,
      Optional<String> failure) {

    public Answer {
      diagnostics = List.copyOf(diagnostics);
    }

    public Answer(String linter, Optional<String> version, List<Diagnostic> diagnostics) {
      this(linter, version, diagnostics, false, Optional.empty());
    }

    public Answer(
        String linter, Optional<String> version, List<Diagnostic> diagnostics, boolean stopped) {
      this(linter, version, diagnostics, stopped, Optional.empty());
    }
  }

  record Diagnostic(String path, int line, String rule, String message, boolean error) {}
}
