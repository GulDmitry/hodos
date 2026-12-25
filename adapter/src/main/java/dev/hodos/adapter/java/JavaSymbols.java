package dev.hodos.adapter.java;

import com.google.re2j.Pattern;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Symbols;
import dev.hodos.core.profile.MentionRule;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

public final class JavaSymbols implements Symbols {

  private static final Pattern SYMBOL =
      Pattern.compile("[A-Z][A-Za-z0-9]*[a-z][A-Za-z0-9]*(#[A-Za-z_][A-Za-z0-9_]*)?");
  private static final char MEMBER = '#';

  private final Path root;
  private final List<String> sources;
  private final TreeFiles files;
  private final DeclaredTypes declaredTypes;
  private final JavaMembers members = new JavaMembers();
  private @Nullable Map<String, Span> declared;
  private @Nullable SortedMap<String, String> texts;

  public JavaSymbols(Path root, List<String> sources, DeclaredTypes declaredTypes) {
    this.root = root;
    this.sources = List.copyOf(sources);
    this.files = new TreeFiles(root);
    this.declaredTypes = declaredTypes;
  }

  @Override
  public boolean hasSourceRoot() {
    return sources.stream().map(root::resolve).anyMatch(Files::isDirectory);
  }

  @Override
  public boolean isSymbol(String word) {
    return SYMBOL.matches(word);
  }

  @Override
  public Optional<Span> declaration(String symbol) {
    int member = symbol.indexOf(MEMBER);
    if (member < 0) {
      return type(symbol);
    }
    String name = symbol.substring(0, member);
    return type(name)
        .flatMap(
            span -> members.declaration(span, source(span), name, symbol.substring(member + 1)));
  }

  @Override
  public Optional<String> text(String symbol) {
    int member = symbol.indexOf(MEMBER);
    String name = member < 0 ? symbol : symbol.substring(0, member);
    Optional<String> named =
        member < 0 ? Optional.empty() : Optional.of(symbol.substring(member + 1));
    return type(name)
        .flatMap(span ->
            members
                .text(span, source(span), name, named)
                .or(() -> named.isPresent() ? Optional.empty() : Optional.of(lines(span))));
  }

  @Override
  public boolean matches(String glob) {
    return files.matches(glob);
  }

  private Optional<Span> type(String name) {
    Map<String, Span> types = declared;
    if (types == null) {
      types = Map.copyOf(types());
      declared = types;
    }
    return Optional.ofNullable(types.get(name));
  }

  private String source(Span span) {
    return texts().getOrDefault(span.file(), "");
  }

  private String lines(Span span) {
    List<String> lines = source(span).lines().toList();
    int first = Math.clamp(span.firstLine() - 1L, 0, lines.size());
    return String.join(
        "\n", lines.subList(first, Math.clamp(span.lastLine(), first, lines.size())));
  }

  public JavaMentions mentions(List<MentionRule> rules) {
    return new JavaMentions(this::texts, rules, declaredTypes);
  }

  public SortedMap<String, String> texts() {
    SortedMap<String, String> read = texts;
    if (read == null) {
      SortedMap<String, String> files = new TreeMap<>();
      sources.stream()
          .map(root::resolve)
          .filter(Files::isDirectory)
          .flatMap(JavaSymbols::javaFiles)
          .forEach(
              file -> files.put(root.relativize(file).toString().replace('\\', '/'), text(file)));
      read = Collections.unmodifiableSortedMap(files);
      texts = read;
    }
    return read;
  }

  private static String text(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private Map<String, Span> types() {
    Map<String, Span> types = new TreeMap<>();
    texts().entrySet().stream()
        .sorted(Comparator.comparing(file -> root.resolve(file.getKey())))
        .forEach(file ->
            declaredTypes
                .of(file.getKey(), file.getValue())
                .forEach(type ->
                    types.putIfAbsent(
                        type.name(), new Span(file.getKey(), type.first(), type.last()))));
    return types;
  }

  private static Stream<Path> javaFiles(Path folder) {
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(file -> file.toString().endsWith(".java")).sorted().toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + folder, e);
    }
  }
}
