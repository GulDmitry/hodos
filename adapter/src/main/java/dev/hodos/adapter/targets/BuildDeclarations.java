package dev.hodos.adapter.targets;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

final class BuildDeclarations {

  private static final Pattern SKIPPED = Pattern.compile("build|\\.gradle|node_modules|out");
  private static final Pattern TASK =
      Pattern.compile(
          "tasks\\s*\\.\\s*(?:register|named|create)\\s*\\(\\s*['\"]([^'\"]+)['\"]"
              + "|\\btask\\s+([A-Za-z_]\\w*)");
  private static final Pattern INCLUDE = Pattern.compile("(?m)^\\s*include\\b([^\\n]*)");
  private static final Pattern QUOTED = Pattern.compile("['\"]([^'\"]+)['\"]");
  private static final Pattern RULE =
      Pattern.compile("(?m)^([A-Za-z0-9_./%-]+(?:[ \\t]+[A-Za-z0-9_./%-]+)*)[ \\t]*::?(?!=)");

  private final Path root;
  private @Nullable Declared declared;

  BuildDeclarations(Path root) {
    this.root = root;
  }

  boolean hasPackageFile() {
    return Files.isRegularFile(root.resolve("package.json"));
  }

  Declared declared() {
    if (declared == null) {
      declared =
          new Declared(
              makeRules(),
              gradle() ? gradleTasks() : Set.of(),
              gradle() ? gradleProjects() : Set.of(),
              hasPackageFile() ? npmScripts() : Set.of());
    }
    return declared;
  }

  Optional<Path> makefile() {
    return Stream.of("GNUmakefile", "makefile", "Makefile")
        .map(root::resolve)
        .filter(Files::isRegularFile)
        .findFirst();
  }

  boolean gradle() {
    return Stream.of("settings.gradle", "settings.gradle.kts", "build.gradle", "build.gradle.kts")
        .anyMatch(name -> Files.isRegularFile(root.resolve(name)));
  }

  private Set<String> makeRules() {
    Set<String> rules = new TreeSet<>();
    makefile()
        .map(BuildDeclarations::read)
        .ifPresent(text ->
            RULE.matcher(text)
                .results()
                .flatMap(match -> Arrays.stream(match.group(1).split("[ \\t]+")))
                .forEach(rules::add));
    return rules;
  }

  private Set<String> gradleTasks() {
    Set<String> tasks = new TreeSet<>();
    gradleScripts()
        .map(BuildDeclarations::read)
        .forEach(text -> {
          Matcher found = TASK.matcher(text);
          while (found.find()) {
            tasks.add(Optional.ofNullable(found.group(1)).orElseGet(() -> found.group(2)));
          }
        });
    return tasks;
  }

  private Set<String> gradleProjects() {
    Set<String> projects = new TreeSet<>();
    Stream.of("settings.gradle", "settings.gradle.kts")
        .map(root::resolve)
        .filter(Files::isRegularFile)
        .map(BuildDeclarations::read)
        .flatMap(text -> INCLUDE.matcher(text).results())
        .flatMap(include -> QUOTED.matcher(include.group(1)).results())
        .map(quoted -> quoted.group(1))
        .map(path -> path.startsWith(":") ? path : ":" + path)
        .forEach(projects::add);
    return projects;
  }

  private Stream<Path> gradleScripts() {
    List<Path> scripts = new ArrayList<>();
    try {
      Files.walkFileTree(
          root,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
              String name = folder.equals(root) ? "" : folder.getFileName().toString();
              return name.startsWith(".") || SKIPPED.matcher(name).matches()
                  ? FileVisitResult.SKIP_SUBTREE
                  : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
              if (attributes.isRegularFile()
                  && file.getFileName().toString().matches(".*\\.gradle(\\.kts)?")) {
                scripts.add(file);
              }
              return FileVisitResult.CONTINUE;
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot scan " + root, e);
    }
    return scripts.stream().sorted();
  }

  private Set<String> npmScripts() {
    JsonNode scripts =
        JsonMapper.builder().build().readTree(read(root.resolve("package.json"))).path("scripts");
    return scripts.properties().stream()
        .map(Map.Entry::getKey)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static String read(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  record Declared(
      Set<String> rules, Set<String> tasks, Set<String> projects, Set<String> scripts) {}
}
