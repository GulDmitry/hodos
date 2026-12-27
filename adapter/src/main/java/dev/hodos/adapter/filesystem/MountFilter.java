package dev.hodos.adapter.filesystem;

import dev.hodos.core.tree.Glob;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

final class MountFilter {

  private final List<Glob> ignored;

  MountFilter(List<Glob> ignored) {
    this.ignored = List.copyOf(ignored);
  }

  boolean kept(Place place, Path file) {
    Path root = place.root();
    Path relative = root.relativize(file);
    String slashed = relative.toString().replace('\\', '/');
    if (ignored.stream().anyMatch(glob -> glob.matches(slashed)) || testSource(slashed)) {
      return false;
    }
    Path folder = root;
    for (int at = 0; at < relative.getNameCount(); at++) {
      folder = folder.resolve(relative.getName(at).toString());
      String name = relative.getName(at).toString();
      boolean directory = at < relative.getNameCount() - 1 || Files.isDirectory(folder);
      if (name.startsWith(".")
          || (directory && generated(name))
          || place.git().leavesOut(folder, directory)) {
        return false;
      }
    }
    return !BinaryExtension.named(extension(file));
  }

  private static boolean testSource(String relative) {
    String slashed = "/" + relative;
    return Stream.of(
                "/src/test/", "/test/", "/tests/", "/src/integrationTest/", "/src/testFixtures/")
            .anyMatch(slashed::contains)
        || Stream.of("Test.java", "Test.php", ".test.ts", ".spec.ts").anyMatch(relative::endsWith);
  }

  private static boolean generated(String folder) {
    return switch (folder) {
      case "build", "target", "node_modules", "dist", "out", "generated", "vendor" -> true;
      case null, default -> false;
    };
  }

  private static String extension(Path file) {
    String name = file.getFileName().toString();
    return name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
  }
}
