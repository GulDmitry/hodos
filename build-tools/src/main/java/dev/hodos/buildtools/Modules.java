package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Modules {

  private static final Pattern INCLUDE =
      Pattern.compile("^include\\s+'([\\w-]+)'", Pattern.MULTILINE);
  private static final Pattern DEPENDENCY = Pattern.compile("project\\(':([\\w-]+)'\\)");

  private final Path root;
  private final List<String> included;

  Modules(Path root) {
    this.root = root;
    this.included = matches(INCLUDE, read(root.resolve("settings.gradle")));
  }

  static String moduleOf(String file) {
    int slash = file.indexOf('/');
    return slash < 0 ? "" : file.substring(0, slash);
  }

  List<String> all() {
    return included;
  }

  List<String> dependentsOf(String module) {
    Set<String> reached = new LinkedHashSet<>(List.of(module));
    boolean grew = true;
    while (grew) {
      grew = false;
      for (String candidate : included) {
        if (!reached.contains(candidate)
            && matches(DEPENDENCY, read(root.resolve(candidate).resolve("build.gradle"))).stream()
                .anyMatch(reached::contains)) {
          reached.add(candidate);
          grew = true;
        }
      }
    }
    return included.stream().filter(reached::contains).toList();
  }

  private static List<String> matches(Pattern pattern, String text) {
    List<String> found = new ArrayList<>();
    Matcher matcher = pattern.matcher(text);
    while (matcher.find()) {
      found.add(matcher.group(1));
    }
    return found;
  }

  private static String read(Path path) {
    try {
      return Files.exists(path) ? Files.readString(path) : "";
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + path, e);
    }
  }
}
