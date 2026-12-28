package dev.hodos.rules;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// One import of every module, made on construction; SharedCodeBase builds one instance per run.
final class CodeBase {

  private final Path root = Path.of(System.getProperty("hodos.root")).toAbsolutePath().normalize();
  private final JavaClasses imported =
      new ClassFileImporter()
          .importPaths(classDirectories().stream().filter(Files::isDirectory).toList());

  JavaClasses classes() {
    return imported;
  }

  JavaClasses mainClasses() {
    return compiledFrom(true);
  }

  JavaClasses testClasses() {
    return compiledFrom(false);
  }

  boolean isSharedByTests(JavaClass type) {
    String outermost = type.getName().split("\\$", -1)[0];
    String name = outermost.substring(outermost.lastIndexOf('.') + 1);
    boolean scanner = "dev.hodos.rules".equals(type.getPackageName()) && !name.endsWith("Test");
    boolean nestedFake =
        Arrays.stream(type.getName().substring(type.getName().lastIndexOf('.') + 1).split("\\$"))
            .anyMatch(part -> part.matches("Fake\\w+"));
    return scanner || nestedFake || name.matches("Test\\w+Builder|package-info");
  }

  List<Path> classDirectories() {
    return Arrays.stream(System.getProperty("hodos.classes").split(";", -1))
        .map(root::resolve)
        .toList();
  }

  List<String> sourceRoots() {
    try (Stream<Path> paths = Files.find(root, 4, (path, _) -> isSourceRoot(path))) {
      return paths.map(path -> root.relativize(path).toString().replace('\\', '/')).toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list the source roots under " + root, e);
    }
  }

  Map<String, Set<String>> checksBySourceRoot() {
    return Arrays.stream(System.getProperty("hodos.checked").split(";", -1))
        .map(row -> row.split("=", 2))
        .collect(Collectors.toMap(row -> row[0], row -> Set.of(row[1].split(",", -1))));
  }

  boolean isDirectory(String file) {
    return Files.isDirectory(root.resolve(file));
  }

  String text(String file) {
    try {
      return Files.readString(root.resolve(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private JavaClasses compiledFrom(boolean main) {
    List<String> directories =
        classDirectories().stream()
            .filter(directory -> isMain(directory) == main)
            .map(directory -> directory.toUri().toString())
            .toList();
    return classes()
        .that(
            DescribedPredicate.describe(
                main ? "compiled from a main source set" : "compiled from a test source set",
                (JavaClass type) ->
                    type.getSource()
                        .map(source -> source.getUri().toString())
                        .filter(uri -> directories.stream().anyMatch(uri::startsWith))
                        .isPresent()));
  }

  private static boolean isMain(Path classDirectory) {
    return "main".equals(String.valueOf(classDirectory.getFileName()));
  }

  private boolean isSourceRoot(Path path) {
    Path relative = root.relativize(path);
    return relative.getNameCount() == 4
        && "src".equals(relative.getName(1).toString())
        && "java".equals(relative.getName(3).toString())
        && !"build-logic".equals(relative.getName(0).toString());
  }
}
