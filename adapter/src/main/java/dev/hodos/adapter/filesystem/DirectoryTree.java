package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.markdown.MarkdownReader;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public final class DirectoryTree implements SpecTree {

  private final Path root;
  private final MarkdownReader reader;

  public DirectoryTree(Path root, MarkdownReader reader) {
    this.root = root;
    this.reader = reader;
  }

  @Override
  public Graph graph() {
    GraphBuilder graph = new GraphBuilder();
    try (Stream<Path> files = Files.walk(root)) {
      files
          .map(root::relativize)
          .filter(this::isVisiblePage)
          .sorted()
          .map(this::read)
          .forEach(graph::add);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the tree under " + root, e);
    }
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

  private boolean isVisiblePage(Path relative) {
    return relative.toString().endsWith(".md")
        && Files.isRegularFile(root.resolve(relative))
        && StreamSupport.stream(relative.spliterator(), false)
            .noneMatch(name -> name.toString().startsWith("."));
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
