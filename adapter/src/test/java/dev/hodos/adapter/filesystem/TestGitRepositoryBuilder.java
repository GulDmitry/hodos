package dev.hodos.adapter.filesystem;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.CommitBuilder;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.FileMode;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectInserter;
import org.eclipse.jgit.lib.PersonIdent;
import org.eclipse.jgit.lib.TreeFormatter;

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

  String commitFileAndGitlink(String file, String content, String gitlink, String linked)
      throws IOException, GitAPIException {
    try (Git git = Git.init().setDirectory(root.toFile()).call();
        ObjectInserter inserter = git.getRepository().newObjectInserter()) {
      TreeFormatter tree = new TreeFormatter();
      tree.append(
          file,
          FileMode.REGULAR_FILE,
          inserter.insert(Constants.OBJ_BLOB, content.getBytes(UTF_8)));
      tree.append(gitlink, FileMode.GITLINK, ObjectId.fromString(linked));
      CommitBuilder commit = new CommitBuilder();
      commit.setTreeId(inserter.insert(tree));
      commit.setAuthor(AUTHOR);
      commit.setCommitter(AUTHOR);
      commit.setMessage("linked");
      ObjectId id = inserter.insert(commit);
      inserter.flush();
      return id.name();
    }
  }

  void stage(String file) throws GitAPIException {
    try (Git git = Git.init().setDirectory(root.toFile()).call()) {
      git.add().addFilepattern(file).call();
    }
  }
}
