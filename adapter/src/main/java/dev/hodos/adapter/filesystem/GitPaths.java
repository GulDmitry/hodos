package dev.hodos.adapter.filesystem;

import java.nio.file.Path;

final class GitPaths {

  private final GitIgnore ignore;
  private final GitAttributes attributes;

  GitPaths(Path root) {
    ignore = new GitIgnore(root);
    attributes = new GitAttributes(root);
  }

  boolean leavesOut(Path path, boolean directory) {
    return ignore.ignores(path, directory) || (!directory && attributes.generated(path));
  }
}
