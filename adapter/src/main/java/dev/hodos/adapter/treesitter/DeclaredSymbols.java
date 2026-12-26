package dev.hodos.adapter.treesitter;

import com.google.re2j.Pattern;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries;
import dev.hodos.core.port.Symbols;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

public final class DeclaredSymbols implements Symbols {

  private static final Pattern SYMBOL = Pattern.compile("[A-Z][A-Za-z0-9]*[a-z][A-Za-z0-9]*");

  private final Path root;
  private final List<String> sources;
  private final SourceQueries queries;
  private @Nullable SortedMap<String, String> texts;
  private @Nullable Map<String, Span> declared;
  private final List<Diagnostic> unparsed = new ArrayList<>();

  public DeclaredSymbols(Path root, List<String> sources, SourceQueries queries) {
    this.root = root;
    this.sources = List.copyOf(sources);
    this.queries = queries;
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
    return Optional.ofNullable(types().get(symbol));
  }

  @Override
  public Optional<String> text(String symbol) {
    return declaration(symbol)
        .map(span -> {
          List<String> lines = texts().getOrDefault(span.file(), "").lines().toList();
          int first = Math.clamp(span.firstLine() - 1L, 0, lines.size());
          return String.join(
              "\n", lines.subList(first, Math.clamp(span.lastLine(), first, lines.size())));
        });
  }

  @Override
  public List<Diagnostic> unparsed() {
    types();
    return List.copyOf(unparsed);
  }

  @Override
  public boolean matches(String glob) {
    return new TreeFiles(root).matches(glob);
  }

  public SortedMap<String, String> texts() {
    SortedMap<String, String> read = texts;
    if (read == null) {
      read = new TreeMap<>();
      for (String folder : sources) {
        Path directory = root.resolve(folder);
        if (Files.isDirectory(directory)) {
          try (Stream<Path> files = Files.walk(directory)) {
            for (Path file :
                files
                    .filter(Files::isRegularFile)
                    .filter(DeclaredSymbols::known)
                    .sorted()
                    .toList()) {
              read.put(root.relativize(file).toString().replace('\\', '/'), Files.readString(file));
            }
          } catch (IOException failure) {
            throw new UncheckedIOException(failure);
          }
        }
      }
      texts = read;
    }
    return read;
  }

  private Map<String, Span> types() {
    Map<String, Span> types = declared;
    if (types == null) {
      types = read();
      declared = types;
    }
    return types;
  }

  private Map<String, Span> read() {
    Map<String, Span> found = new TreeMap<>();
    for (Map.Entry<String, String> file : texts().entrySet()) {
      language(file.getKey())
          .ifPresent(language -> {
            String query = language + "/types";
            SourceQueries.Result result =
                queries.run(language, query, file.getKey(), file.getValue());
            result
                .parseError()
                .ifPresent(span ->
                    unparsed.add(
                        new Diagnostic(Diagnostic.UNPARSED_SOURCE, file.getKey(), List.of(span))));
            for (SourceQueries.Match match : result.matches()) {
              found.putIfAbsent(
                  match.first("type").orElseThrow().text(),
                  match.first("decl").orElseThrow().span());
            }
          });
    }
    return found;
  }

  private static boolean known(Path file) {
    String name = file.toString();
    return language(name).isPresent();
  }

  private static Optional<String> language(String name) {
    if (name.endsWith(".php")) {
      return Optional.of("php");
    }
    return name.endsWith(".ts") && !name.endsWith(".d.ts")
        ? Optional.of("typescript")
        : Optional.empty();
  }
}
