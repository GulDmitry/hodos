package dev.hodos.adapter.java;

import dev.hodos.core.graph.Span;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

final class JavaTexts {

  private final Path root;
  private final List<String> sources;
  private @Nullable SortedMap<String, String> texts;

  JavaTexts(Path root, List<String> sources) {
    this.root = root;
    this.sources = sources;
  }

  String source(Span span) {
    return texts().getOrDefault(span.file(), "");
  }

  String lines(Span span) {
    List<String> lines = source(span).lines().toList();
    int first = Math.clamp(span.firstLine() - 1L, 0, lines.size());
    return String.join(
        "\n", lines.subList(first, Math.clamp(span.lastLine(), first, lines.size())));
  }

  SortedMap<String, String> texts() {
    SortedMap<String, String> read = texts;
    if (read == null) {
      SortedMap<String, String> files = new TreeMap<>();
      sources.stream()
          .map(root::resolve)
          .filter(Files::isDirectory)
          .flatMap(JavaTexts::javaFiles)
          .forEach(
              file -> files.put(root.relativize(file).toString().replace('\\', '/'), read(file)));
      read = Collections.unmodifiableSortedMap(files);
      texts = read;
    }
    return read;
  }

  private static String read(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static Stream<Path> javaFiles(Path folder) {
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(file -> file.toString().endsWith(".java")).sorted().toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + folder, e);
    }
  }
}
