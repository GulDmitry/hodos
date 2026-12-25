package dev.hodos.cli;

import java.io.IOException;
import java.nio.file.Files;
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

  String url() {
    return root.toUri().toString();
  }

  void commit(String file, String text) throws IOException, GitAPIException {
    Path path = root.resolve(file);
    Files.createDirectories(path.getParent());
    Files.writeString(path, text);
    try (Git git = Git.init().setDirectory(root.toFile()).setInitialBranch("main").call()) {
      git.add().addFilepattern(file).call();
      git.commit().setMessage(file).setAuthor(AUTHOR).setCommitter(AUTHOR).setSign(false).call();
    }
  }

  void commitAll(String message) throws GitAPIException {
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(".").call();
      git.commit().setMessage(message).setAuthor(AUTHOR).setCommitter(AUTHOR).setSign(false).call();
    }
  }
}
