package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GitIgnoreTest {

  @TempDir private Path root;

  @Test
  void aPathRuleOfHigherFileMatchesIsIgnored() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "build/\nvendor/*.md\n");

    GitIgnore ignore = new GitIgnore(root);

    assertThat(ignore.ignores(root.resolve("docs/build"), true)).isTrue();
    assertThat(ignore.ignores(root.resolve("docs/build"), false)).isFalse();
    assertThat(ignore.ignores(root.resolve("vendor/README.md"), false)).isTrue();
    assertThat(ignore.ignores(root.resolve("README.md"), false)).isFalse();
  }

  @Test
  void aNestedFileReIncludesWhatHigherFileIgnores() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.md\n");
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(root.resolve("docs/.gitignore"), "!README.md\n");

    GitIgnore ignore = new GitIgnore(root);

    assertThat(ignore.ignores(root.resolve("docs/README.md"), false)).isFalse();
    assertThat(ignore.ignores(root.resolve("docs/notes.md"), false)).isTrue();
  }

  @Test
  void aRuleAboveTheDirectoryGivenStillApplies() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "/docs/_build/\n");
    Path docs = Files.createDirectories(root.resolve("docs"));

    GitIgnore ignore = new GitIgnore(docs);

    assertThat(ignore.ignores(docs.resolve("_build"), true)).isTrue();
    assertThat(ignore.ignores(docs.resolve("guide/_build"), true)).isFalse();
  }

  @Test
  void aRuleInsideTheDirectoryGivenUnderIgnoredOneStillApplies() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "build/**\n");
    Path site = Files.createDirectories(root.resolve("build/site"));
    Files.writeString(site.resolve(".gitignore"), "drafts/\n");

    GitIgnore ignore = new GitIgnore(site);

    assertThat(ignore.ignores(site.resolve("drafts"), true)).isTrue();
    assertThat(ignore.ignores(site.resolve("index.md"), false)).isFalse();
  }

  @Test
  void aRuleOutsideTheRepositoryIsNotRead() throws IOException {
    Files.writeString(root.resolve(".gitignore"), "*.md\n");
    Files.createDirectories(root.resolve("repository/.git"));
    Path repository = root.resolve("repository");

    GitIgnore ignore = new GitIgnore(repository);

    assertThat(ignore.ignores(repository.resolve("README.md"), false)).isFalse();
  }

  @Test
  void aGitFileMarksRepositoryAsGitDirectoryDoes() throws IOException {
    Files.writeString(root.resolve(".git"), "gitdir: ../main/.git/worktrees/feature\n");
    Files.writeString(root.resolve(".gitignore"), "build/\n");

    GitIgnore ignore = new GitIgnore(root);

    assertThat(ignore.ignores(root.resolve("build"), true)).isTrue();
  }

  @Test
  void aGitignoreThatCannotBeReadFailsTheRun() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.createDirectories(root.resolve(".gitignore"));

    GitIgnore ignore = new GitIgnore(root);

    assertThatThrownBy(() -> ignore.ignores(root.resolve("README.md"), false))
        .isInstanceOf(UncheckedIOException.class)
        .hasMessageContaining(".gitignore");
  }
}
