package dev.hodos.adapter.java;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.google.re2j.Pattern;
import dev.hodos.adapter.filesystem.GitIgnore;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Symbols;
import dev.hodos.core.tree.Glob;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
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
  private final GitIgnore ignore;
  private @Nullable Map<String, Span> declared;
  private @Nullable List<Path> files;

  public JavaSymbols(Path root, List<String> sources) {
    this.root = root;
    this.sources = List.copyOf(sources);
    this.ignore = new GitIgnore(root);
  }

  @Override
  public boolean isSymbol(String word) {
    return SYMBOL.matches(word);
  }

  @Override
  public Optional<Span> declaration(String symbol) {
    Map<String, Span> types = declared;
    if (types == null) {
      types = types();
      declared = types;
    }
    return Optional.ofNullable(types.get(symbol));
  }

  @Override
  public boolean matches(String glob) {
    Glob matcher = new Glob(glob);
    List<Path> read = files;
    if (read == null) {
      read = files();
      files = read;
    }
    return read.stream().anyMatch(matcher::matches);
  }

  private List<Path> files() {
    List<Path> found = new ArrayList<>();
    try {
      Files.walkFileTree(
          root,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
              return folder.equals(root) || kept(folder, true)
                  ? FileVisitResult.CONTINUE
                  : FileVisitResult.SKIP_SUBTREE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
              if (kept(file, false)) {
                found.add(root.relativize(file));
              }
              return FileVisitResult.CONTINUE;
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the tree under " + root, e);
    }
    return List.copyOf(found);
  }

  private boolean kept(Path path, boolean directory) {
    return !path.getFileName().toString().startsWith(".") && !ignore.ignores(path, directory);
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
