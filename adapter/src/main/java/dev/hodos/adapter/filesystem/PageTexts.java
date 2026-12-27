package dev.hodos.adapter.filesystem;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

final class PageTexts {

  private final Path root;
  private final PageWalker pages;
  private final Map<String, String> overlay;
  private final Map<String, Optional<String>> texts = new ConcurrentHashMap<>();

  PageTexts(Path root, Map<String, String> overlay) {
    this.root = root;
    this.pages = new PageWalker(root);
    this.overlay = Map.copyOf(overlay);
  }

  List<String> paths() {
    var paths = new TreeSet<>(overlay.keySet());
    paths.addAll(walked());
    return List.copyOf(paths);
  }

  SortedMap<String, String> sources() {
    SortedMap<String, String> files = new TreeMap<>();
    walked().forEach(file -> files.put(file, text(file).orElseThrow()));
    files.putAll(overlay);
    return files;
  }

  boolean holds(String path) {
    if (overlay.containsKey(path)) {
      return true;
    }
    try {
      return Files.exists(root.resolve(path));
    } catch (InvalidPathException _) {
      return false;
    }
  }

  Optional<String> text(String path) {
    return texts.computeIfAbsent(path, this::read);
  }

  private List<String> walked() {
    return pages.pages().stream()
        .map(root::relativize)
        .map(file -> file.toString().replace('\\', '/'))
        .toList();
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
