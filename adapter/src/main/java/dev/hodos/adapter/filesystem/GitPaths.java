package dev.hodos.adapter.filesystem;

import java.nio.file.Files;
import java.nio.file.Path;

final class GitPaths {

  private final GitIgnore ignore;
  private final GitAttributes attributes;

  GitPaths(Path root) {
    ignore = new GitIgnore(root);
    attributes = new GitAttributes(root);
  }

  /**
   * A folder holding a {@code .git} file is another checkout of a repository, never this tree's.
   */
  static boolean nestedWorktree(Path folder) {
    return Files.isRegularFile(folder.resolve(".git"));
  }

  boolean leavesOut(Path path, boolean directory) {
    return ignore.ignores(path, directory) || (!directory && attributes.generated(path));
  }
}
