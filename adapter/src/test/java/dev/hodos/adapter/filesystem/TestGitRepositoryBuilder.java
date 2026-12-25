package dev.hodos.adapter.filesystem;

import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.PersonIdent;

final class TestGitRepositoryBuilder {

  private static final PersonIdent AUTHOR =
      new PersonIdent("A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);

  private final Path root;

  TestGitRepositoryBuilder(Path root) {
    this.root = root;
  }

  String commitAll(String message) throws GitAPIException {
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(".").call();
      return git.commit()
          .setMessage(message)
          .setAuthor(AUTHOR)
          .setCommitter(AUTHOR)
          .setSign(false)
          .call()
          .getName();
    }
  }

  void stage(String file) throws GitAPIException {
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(file).call();
    }
  }
}
