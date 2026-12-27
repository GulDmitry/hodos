package dev.hodos.adapter.filesystem;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.eclipse.jgit.lib.FileMode;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.treewalk.FileTreeIterator;
import org.eclipse.jgit.treewalk.TreeWalk;
import org.eclipse.jgit.treewalk.filter.AndTreeFilter;
import org.eclipse.jgit.treewalk.filter.NotIgnoredFilter;
import org.eclipse.jgit.treewalk.filter.PathFilter;
import org.eclipse.jgit.treewalk.filter.TreeFilter;

/**
 * A revision of the tree, written once under {@code .hodos/revisions/<commit>/} as its commit held
 * it.
 */
public final class GitRevisions {

  private static final String HODOS_FOLDER = ".hodos/";

  private final Path root;

  public GitRevisions(Path root) {
    this.root = root.toAbsolutePath().normalize();
  }

  public Path tree(String revision) {
    try (Repository repository = repository();
        RevWalk walk = new RevWalk(repository)) {
      RevCommit commit = walk.parseCommit(commit(repository, revision));
      Path folder = root.resolve(".hodos").resolve("revisions").resolve(commit.name());
      if (!Files.isDirectory(folder)) {
        write(repository, commit, prefix(repository), folder);
      }
      return folder;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the revision `" + revision + "` of " + root, e);
    }
  }

  /** Every path, relative to the tree, that differs between the revision and the working tree. */
  public SortedSet<String> touched(String revision) {
    try (Repository repository = repository();
        RevWalk walk = new RevWalk(repository);
        TreeWalk files = new TreeWalk(repository)) {
      String prefix = prefix(repository);
      files.addTree(walk.parseCommit(commit(repository, revision)).getTree());
      files.addTree(new FileTreeIterator(repository));
      files.setRecursive(true);
      TreeFilter changed = AndTreeFilter.create(TreeFilter.ANY_DIFF, new NotIgnoredFilter(1));
      files.setFilter(
          prefix.isEmpty() ? changed : AndTreeFilter.create(PathFilter.create(prefix), changed));
      SortedSet<String> touched = new TreeSet<>();
      while (files.next()) {
        String path =
            prefix.isEmpty()
                ? files.getPathString()
                : files.getPathString().substring(prefix.length() + 1);
        if (!path.startsWith(HODOS_FOLDER)) {
          touched.add(path);
        }
      }
      return touched;
    } catch (IOException e) {
      throw new UncheckedIOException(
          "Cannot compare the revision `" + revision + "` of " + root, e);
    }
  }

  private Repository repository() throws IOException {
    FileRepositoryBuilder builder = new FileRepositoryBuilder().findGitDir(root.toFile());
    if (builder.getGitDir() == null) {
      throw new RevisionException(root + " is in no git repository, so it has no revision");
    }
    return builder.build();
  }

  private static ObjectId commit(Repository repository, String revision) throws IOException {
    ObjectId id = repository.resolve(revision + "^{commit}");
    if (id == null) {
      throw new RevisionException("no commit carries the revision `" + revision + "`");
    }
    return id;
  }

  private String prefix(Repository repository) throws IOException {
    String relative =
        repository.getWorkTree().toPath().toRealPath().relativize(root.toRealPath()).toString();
    return relative.replace('\\', '/');
  }

  private static void write(Repository repository, RevCommit commit, String prefix, Path folder)
      throws IOException {
    Files.createDirectories(folder.getParent());
    Path temporary = Files.createTempDirectory(folder.getParent(), "writing-");
    boolean moved = false;
    try {
      copy(repository, commit, prefix, temporary);
      Files.move(temporary, folder, StandardCopyOption.ATOMIC_MOVE);
      moved = true;
    } finally {
      if (!moved) {
        remove(temporary);
      }
    }
  }

  private static void copy(Repository repository, RevCommit commit, String prefix, Path temporary)
      throws IOException {
    try (TreeWalk files = new TreeWalk(repository)) {
      files.addTree(commit.getTree());
      files.setRecursive(true);
      if (!prefix.isEmpty()) {
        files.setFilter(PathFilter.create(prefix));
      }
      while (files.next()) {
        if (files.getFileMode(0).equals(FileMode.GITLINK)) {
          continue;
        }
        String path =
            prefix.isEmpty()
                ? files.getPathString()
                : files.getPathString().substring(prefix.length() + 1);
        Path target = temporary.resolve(path).normalize();
        Files.createDirectories(target.getParent());
        try (OutputStream out = Files.newOutputStream(target)) {
          repository.open(files.getObjectId(0)).copyTo(out);
        }
      }
    }
  }

  private static void remove(Path folder) throws IOException {
    try (Stream<Path> held = Files.walk(folder)) {
      for (Path each : held.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(each);
      }
    }
  }
}
