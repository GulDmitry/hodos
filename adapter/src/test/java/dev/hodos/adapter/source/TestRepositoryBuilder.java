package dev.hodos.adapter.source;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.PersonIdent;

final class TestRepositoryBuilder {

  private static final PersonIdent AUTHOR =
      new PersonIdent("A", "a@example.org", Instant.parse("2026-01-10T00:00:00Z"), ZoneOffset.UTC);

  private final Path root;

  TestRepositoryBuilder(Path root) {
    this.root = root;
  }

  String url() {
    return root.toUri().toString();
  }

  String commit(String file, String text) throws IOException, GitAPIException {
    Files.createDirectories(root);
    Files.writeString(root.resolve(file), text);
    try (Git git = Git.init().setDirectory(root.toFile()).setInitialBranch("main").call()) {
      git.add().addFilepattern(file).call();
      return git.commit()
          .setMessage(file)
          .setAuthor(AUTHOR)
          .setCommitter(AUTHOR)
          .setSign(false)
          .call()
          .getName();
    }
  }
}
