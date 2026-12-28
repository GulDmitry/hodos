package dev.hodos.harness.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// A repository holding the backlog task ABC-7 and the AGENTS.md table a brief reads.
final class TestBriefBuilder {

  private static final String TASK =
      """
      ---
      id: ABC-7
      ---

      ## Description

      <!-- SECTION:DESCRIPTION:BEGIN -->
      Why: the gate is slow.
      <!-- SECTION:DESCRIPTION:END -->

      ## Implementation Plan

      <!-- SECTION:PLAN:BEGIN -->
      Stream 1: skeleton
      1. Files `core/Kind.java`.
      Stream 2: gates
      2. Files `check/src/Gate.java`, `harness/src/Other.java`. WHEN a, THEN b.
      Stream 3: docs
      3. Files `docs/usage.md`.
      <!-- SECTION:PLAN:END -->

      ## Implementation Notes

      <!-- SECTION:NOTES:BEGIN -->
      Decided:
      - one choice
      Evidence: a long read
      Next action: launch.
      <!-- SECTION:NOTES:END -->
      """;

  private static final String AGENTS =
      """
      # rules

      ## Read before you plan or change

      | about to touch | read first |
      |----------------|------------|
      | a gate, a finding | [`check`](openspec/specs/check/spec.md), [`links`](openspec/specs/links/spec.md) |
      | the graph | [`graph`](openspec/specs/graph/spec.md) |
      | a test | [`testing`](docs/rules/testing.md) |
      | a style | [`style`](docs/rules/style.md) |
      | a comment | [`style`](docs/rules/style.md) |
      | a doc | [`style`](docs/rules/style.md) |

      ## Code
      """;

  private final Path repository;

  TestBriefBuilder(Path repository) {
    this.repository = repository;
  }

  TestBriefBuilder task() throws IOException {
    Files.createDirectories(repository.resolve("backlog/tasks"));
    Files.writeString(repository.resolve("backlog/tasks/abc-7 - gates.md"), TASK);
    return this;
  }

  TestBriefBuilder agents() throws IOException {
    Files.writeString(repository.resolve("AGENTS.md"), AGENTS);
    return this;
  }

  TestBriefBuilder agentsWithRow(String row) throws IOException {
    Files.writeString(
        repository.resolve("AGENTS.md"), AGENTS.replace("## Code", row + "\n\n## Code"));
    return this;
  }
}
