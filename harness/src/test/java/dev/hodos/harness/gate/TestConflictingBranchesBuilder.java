package dev.hodos.harness.gate;

import dev.hodos.harness.host.TestGitRepoBuilder;
import java.nio.file.Path;

final class TestConflictingBranchesBuilder {

  private final Path repository;

  TestConflictingBranchesBuilder(Path repository) {
    this.repository = repository;
  }

  TestGitRepoBuilder build() {
    return new TestGitRepoBuilder(repository)
        .onRelease("c.txt", "base", "base c")
        .branch("one", "a.txt", "a", "first")
        .branch("two", "c.txt", "mine", "second")
        .onRelease("c.txt", "theirs", "release c");
  }
}
