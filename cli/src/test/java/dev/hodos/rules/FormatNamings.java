package dev.hodos.rules;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.SimpleName;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.expr.TextBlockLiteralExpr;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

// The words of gradle/format-names.txt that identifiers and literals of core and check name; the
// lines after the marker count in main source sets only.
final class FormatNamings {

  private static final Set<String> RINGS = Set.of("core", "check");
  private static final String MAIN_ONLY =
      "# main only: a fixture of a generic gate may name a file or a profile";

  private final Path root = Path.of(System.getProperty("hodos.root"));
  private final JavaParser parser =
      new JavaParser(
          new ParserConfiguration()
              .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25)
              .setAttributeComments(false));
  private final Set<String> everywhere;
  private final Set<String> inMain;
  private final List<String> sourceRoots;

  FormatNamings(String names, List<String> sourceRoots) {
    List<String> lines = List.of(names.split("\\R"));
    everywhere = Set.copyOf(lines.subList(0, lines.indexOf(MAIN_ONLY)));
    inMain = Set.copyOf(lines);
    this.sourceRoots =
        sourceRoots.stream()
            .filter(sourceRoot -> RINGS.contains(sourceRoot.substring(0, sourceRoot.indexOf('/'))))
            .toList();
  }

  Set<String> found() {
    return sourceRoots.stream()
        .flatMap(sourceRoot ->
            javaFiles(root.resolve(sourceRoot))
                .flatMap(file ->
                    namings(file, sourceRoot.endsWith("/src/main/java") ? inMain : everywhere)))
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private Stream<String> namings(Path file, Set<String> names) {
    CompilationUnit unit = parser.parse(read(file)).getResult().orElseThrow();
    String relative = root.relativize(file).toString().replace('\\', '/');
    return Stream.concat(
            unit.findAll(SimpleName.class).stream().map(SimpleName::getIdentifier),
            Stream.concat(
                unit.findAll(StringLiteralExpr.class).stream().map(StringLiteralExpr::asString),
                unit.findAll(TextBlockLiteralExpr.class).stream()
                    .map(TextBlockLiteralExpr::asString)))
        .flatMap(text -> words(text, names))
        .distinct()
        .map(word -> relative + ": `" + word + "`");
  }

  private static Stream<String> words(String text, Set<String> names) {
    String[] tokens =
        Arrays.stream(text.split("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])|[^A-Za-z0-9]+"))
            .filter(token -> !token.isEmpty())
            .map(String::toLowerCase)
            .toArray(String[]::new);
    return Stream.concat(
            Arrays.stream(tokens),
            IntStream.range(0, Math.max(0, tokens.length - 1))
                .mapToObj(at -> tokens[at] + tokens[at + 1]))
        .filter(names::contains);
  }

  private static Stream<Path> javaFiles(Path sourceRoot) {
    try (Stream<Path> paths = Files.walk(sourceRoot)) {
      return paths.filter(path -> path.toString().endsWith(".java")).sorted().toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + sourceRoot, e);
    }
  }

  private static String read(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
