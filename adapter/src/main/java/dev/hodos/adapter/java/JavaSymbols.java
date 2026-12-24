package dev.hodos.adapter.java;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.google.re2j.Pattern;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Symbols;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

public final class JavaSymbols implements Symbols {

  private static final Pattern SYMBOL = Pattern.compile("[A-Z][A-Za-z0-9]*[a-z][A-Za-z0-9]*");

  private final Path root;
  private final List<String> sources;
  private final TreeFiles files;
  private @Nullable Map<String, Span> declared;

  public JavaSymbols(Path root, List<String> sources) {
    this.root = root;
    this.sources = List.copyOf(sources);
    this.files = new TreeFiles(root);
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
    Map<String, Span> types = declared;
    if (types == null) {
      types = Map.copyOf(types());
      declared = types;
    }
    return Optional.ofNullable(types.get(symbol));
  }

  @Override
  public boolean matches(String glob) {
    return files.matches(glob);
  }

  public SortedMap<String, String> texts() {
    SortedMap<String, String> texts = new TreeMap<>();
    sources.stream()
        .map(root::resolve)
        .filter(Files::isDirectory)
        .flatMap(JavaSymbols::javaFiles)
        .forEach(
            file -> texts.put(root.relativize(file).toString().replace('\\', '/'), text(file)));
    return texts;
  }

  private static String text(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private Map<String, Span> types() {
    JavaParser parser =
        new JavaParser(
            new ParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25));
    Map<String, Span> types = new TreeMap<>();
    sources.stream()
        .map(root::resolve)
        .filter(Files::isDirectory)
        .flatMap(JavaSymbols::javaFiles)
        .sorted()
        .forEach(file ->
            parse(parser, file).stream()
                .flatMap(unit -> unit.findAll(TypeDeclaration.class).stream())
                .forEach(type -> types.putIfAbsent(type.getNameAsString(), span(file, type))));
    return types;
  }

  private Span span(Path file, TypeDeclaration<?> type) {
    String path = root.relativize(file).toString().replace('\\', '/');
    return type.getRange()
        .map(range -> new Span(path, range.begin.line, range.end.line))
        .orElse(new Span(path, 1, 1));
  }

  private static Stream<Path> javaFiles(Path folder) {
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(file -> file.toString().endsWith(".java")).sorted().toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + folder, e);
    }
  }

  private static Optional<CompilationUnit> parse(JavaParser parser, Path file) {
    try {
      return parser.parse(file).getResult();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
