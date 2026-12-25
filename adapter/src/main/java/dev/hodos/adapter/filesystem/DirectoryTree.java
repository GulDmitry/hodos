package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.profile.Reading;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.MentionRule;
import dev.hodos.core.tree.DocumentTree;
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
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public final class DirectoryTree implements SpecTree {

  private final List<String> read = List.of(".md", ".yml", ".yaml");

  private final Path root;
  private final ProfileReader reader;
  private final GitPaths git;
  private final DocumentTreeBuilder documents = new DocumentTreeBuilder();
  private final Map<String, Optional<String>> texts = new ConcurrentHashMap<>();

  public DirectoryTree(Path root, ProfileReader reader) {
    this.root = root;
    this.reader = reader;
    this.git = new GitPaths(root);
  }

  public List<MentionRule> codeMentions() {
    return reader.codeMentions();
  }

  @Override
  public Graph graph() {
    Reading reading = reader.read(sources());
    return new GraphBuilder().add(reading.pages()).add(reading.facts()).build();
  }

  public SortedMap<String, String> sources() {
    SortedMap<String, String> files = new TreeMap<>();
    pages().stream()
        .map(root::relativize)
        .map(file -> file.toString().replace('\\', '/'))
        .forEach(file -> files.put(file, text(file).orElseThrow()));
    return files;
  }

  @Override
  public boolean holds(String path) {
    try {
      return Files.exists(root.resolve(path));
    } catch (InvalidPathException _) {
      return false;
    }
  }

  @Override
  public SortedMap<String, String> aliases() {
    return reader.aliases(sources());
  }

  @Override
  public Set<NodeKind> kinds() {
    return reader.kinds();
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return text(path)
        .filter(_ -> path.endsWith(".md"))
        .map(written -> documents.read(path, written));
  }

  @Override
  public Optional<String> text(String path) {
    return texts.computeIfAbsent(path, this::read);
  }

  private Optional<String> read(String path) {
    Path file = root.resolve(path);
    if (!Files.isRegularFile(file)) {
      return Optional.empty();
    }
    try {
      return Optional.of(Files.readString(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + path, e);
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
              if (read.stream().anyMatch(file.toString()::endsWith)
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
