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
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public final class DirectoryTree implements SpecTree {

  private final Path root;
  private final ProfileReader reader;
  private final PageWalker pages;
  private final Map<String, String> overlay;
  private final DocumentTreeBuilder documents = new DocumentTreeBuilder();
  private final Map<String, Optional<String>> texts = new ConcurrentHashMap<>();

  public DirectoryTree(Path root, ProfileReader reader) {
    this(root, reader, Map.of());
  }

  /** A tree whose pages in {@code overlay}, by path, are read from memory in place of the disk. */
  public DirectoryTree(Path root, ProfileReader reader, Map<String, String> overlay) {
    this.root = root;
    this.reader = reader;
    this.pages = new PageWalker(root);
    this.overlay = Map.copyOf(overlay);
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
    pages.pages().stream()
        .map(root::relativize)
        .map(file -> file.toString().replace('\\', '/'))
        .forEach(file -> files.put(file, text(file).orElseThrow()));
    files.putAll(overlay);
    return files;
  }

  @Override
  public boolean holds(String path) {
    if (overlay.containsKey(path)) {
      return true;
    }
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
    if (overlay.containsKey(path)) {
      return Optional.of(overlay.get(path));
    }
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
}
