package dev.hodos.adapter.filesystem;

import dev.hodos.core.port.History;
import dev.hodos.core.port.Introduced;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Optional;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevSort;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.treewalk.TreeWalk;

public final class GitHistory implements History {

  private final Path root;

  public GitHistory(Path root) {
    this.root = root.toAbsolutePath().normalize();
  }

  @Override
  public Optional<Introduced> first(String path) {
    FileRepositoryBuilder builder = new FileRepositoryBuilder().findGitDir(root.toFile());
    if (builder.getGitDir() == null) {
      return Optional.empty();
    }
    try (Repository repository = builder.build();
        RevWalk walk = new RevWalk(repository)) {
      ObjectId head = repository.resolve("HEAD");
      if (head == null) {
        return Optional.empty();
      }
      walk.markStart(walk.parseCommit(head));
      walk.sort(RevSort.TOPO);
      walk.sort(RevSort.REVERSE, true);
      String relative =
          repository
              .getWorkTree()
              .toPath()
              .toRealPath()
              .relativize(root.toRealPath().resolve(path))
              .toString()
              .replace('\\', '/');
      RevCommit holding = null;
      for (RevCommit commit : walk) {
        try (TreeWalk held = TreeWalk.forPath(repository, relative, commit.getTree())) {
          if (held != null) {
            holding = commit;
            break;
          }
        }
      }
      return Optional.ofNullable(holding).map(GitHistory::introduced);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the history of " + root, e);
    }
  }

  private static Introduced introduced(RevCommit commit) {
    return new Introduced(
        commit.getName(),
        commit.getParentCount() == 0
            ? Optional.empty()
            : Optional.of(commit.getParent(0).getName()));
  }
}
