package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public final class DirectoryTree implements SpecTree {

  private final Path root;
  private final MarkdownReader reader;
  private final GitIgnore ignore;

  public DirectoryTree(Path root, MarkdownReader reader) {
    this.root = root;
    this.reader = reader;
    this.ignore = new GitIgnore(root);
  }

  @Override
  public Graph graph() {
    GraphBuilder graph = new GraphBuilder();
    pages().stream().map(root::relativize).sorted().map(this::read).forEach(graph::add);
    return graph.build();
  }

  @Override
  public boolean holds(String path) {
    try {
      return Files.exists(root.resolve(path));
    } catch (InvalidPathException _) {
      return false;
    }
  }

  private List<Path> pages() {
    List<Path> pages = new ArrayList<>();
    try {
      Files.walkFileTree(
          root,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
              return folder.equals(root) || isRead(folder, true)
                  ? FileVisitResult.CONTINUE
                  : FileVisitResult.SKIP_SUBTREE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
              if (file.toString().endsWith(".md")
                  && Files.isRegularFile(file)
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

  private boolean isRead(Path path, boolean directory) {
    return !path.getFileName().toString().startsWith(".") && !ignore.ignores(path, directory);
  }

  private Fragment read(Path relative) {
    try {
      return reader.read(
          relative.toString().replace('\\', '/'), Files.readString(root.resolve(relative)));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + relative, e);
    }
  }
}
