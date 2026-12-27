package dev.hodos.adapter.filesystem;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

final class PageWalker {

  private static final Pattern READ = Pattern.compile("\\.(md|yml|yaml)$");

  private final Path root;
  private final GitPaths git;

  PageWalker(Path root) {
    this.root = root;
    this.git = new GitPaths(root);
  }

  List<Path> pages() {
    List<Path> pages = new ArrayList<>();
    try {
      Files.walkFileTree(
          root,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
              return folder.equals(root)
                      || (isRead(folder, true) && !GitPaths.nestedWorktree(folder))
                  ? FileVisitResult.CONTINUE
                  : FileVisitResult.SKIP_SUBTREE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
              if (READ.matcher(file.toString()).find()
                  && Files.isRegularFile(file)
                  && !linkedInside(file)
                  && isRead(file, false)) {
                pages.add(file);
              }
              return FileVisitResult.CONTINUE;
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the tree under " + root, e);
    }
    return pages;
  }

  private boolean linkedInside(Path file) {
    try {
      return Files.isSymbolicLink(file) && file.toRealPath().startsWith(root.toRealPath());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot resolve the link " + file, e);
    }
  }

  private boolean isRead(Path path, boolean directory) {
    return !path.getFileName().toString().startsWith(".") && !git.leavesOut(path, directory);
  }
}
