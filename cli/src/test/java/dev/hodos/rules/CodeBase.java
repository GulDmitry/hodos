package dev.hodos.rules;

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

final class CodeBase {

  private final Path root = Path.of(System.getProperty("hodos.root"));

  JavaClasses classes() {
    return importOf(classDirectories());
  }

  JavaClasses mainClasses() {
    return importOf(classDirectories().stream().filter(CodeBase::isMain).toList());
  }

  JavaClasses testClasses() {
    return importOf(classDirectories().stream().filter(directory -> !isMain(directory)).toList());
  }

  boolean isSharedByTests(JavaClass type) {
    String outermost = type.getName().split("\\$", -1)[0];
    String name = outermost.substring(outermost.lastIndexOf('.') + 1);
    boolean scanner = "dev.hodos.rules".equals(type.getPackageName()) && !name.endsWith("Test");
    return scanner || name.matches("Fake\\w+|Test\\w+Builder|package-info");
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

  String text(String file) {
    try {
      return Files.readString(root.resolve(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static JavaClasses importOf(List<Path> directories) {
    return new ClassFileImporter()
        .importPaths(directories.stream().filter(Files::isDirectory).toList());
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
