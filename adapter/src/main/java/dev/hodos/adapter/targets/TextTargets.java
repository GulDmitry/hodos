package dev.hodos.adapter.targets;

import dev.hodos.core.config.Commands.KnownTarget;
import dev.hodos.core.port.BuildTargets;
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

public final class TextTargets implements BuildTargets {

  private static final Set<String> GRADLE = Set.of("./gradlew", "gradlew", "gradle", "gradlew.bat");
  private static final Set<String> GRADLE_VALUED =
      Set.of(
          "--tests",
          "-I",
          "--init-script",
          "-c",
          "--settings-file",
          "--console",
          "--warning-mode",
          "--max-workers",
          "-g",
          "--gradle-user-home",
          "--write-verification-metadata",
          "--dependency-verification",
          "--priority");
  private static final Set<String> MAKE_VALUED = Set.of("-f", "--file");
  private static final Set<String> ELSEWHERE =
      Set.of("-p", "--project-dir", "--include-build", "-C", "--directory");
  private static final Set<String> GRADLE_BUILT_IN =
      Set.of(
          "help",
          "tasks",
          "projects",
          "dependencies",
          "dependencyInsight",
          "properties",
          "wrapper",
          "init",
          "buildEnvironment",
          "outgoingVariants",
          "resolvableConfigurations",
          "javaToolchains",
          "components",
          "dependentComponents",
          "model",
          "updateDaemonJvm");
  private static final Set<String> SKIPPED = Set.of("build", ".gradle", "node_modules", "out");
  private static final Pattern TASK =
      Pattern.compile(
          "tasks\\s*\\.\\s*(?:register|named|create)\\s*\\(\\s*['\"]([^'\"]+)['\"]"
              + "|\\btask\\s+([A-Za-z_]\\w*)");
  private static final Pattern INCLUDE = Pattern.compile("(?m)^\\s*include\\b([^\\n]*)");
  private static final Pattern QUOTED = Pattern.compile("['\"]([^'\"]+)['\"]");
  private static final Pattern RULE =
      Pattern.compile("(?m)^([A-Za-z0-9_./%-]+(?:[ \\t]+[A-Za-z0-9_./%-]+)*)[ \\t]*::?(?!=)");

  private final Path root;
  private final List<KnownTarget> known;
  private @Nullable Declared declared;

  public TextTargets(Path root, List<KnownTarget> known) {
    this.root = root;
    this.known = List.copyOf(known);
  }

  @Override
  public boolean holdsBuildFile() {
    return makefile().isPresent() || gradle() || Files.isRegularFile(root.resolve("package.json"));
  }

  @Override
  public List<Target> named(String line) {
    String placeheld = line.replaceAll("<[^>]*>", "<placeholder>");
    return Arrays.stream(placeheld.split("&&|\\|\\||;|\\|"))
        .map(TextTargets::words)
        .flatMap(this::targets)
        .toList();
  }

  private Stream<Target> targets(List<String> words) {
    if (words.isEmpty() || words.stream().anyMatch(ELSEWHERE::contains)) {
      return Stream.empty();
    }
    String runner = words.getFirst();
    List<String> rest = words.subList(1, words.size());
    if (GRADLE.contains(runner) && gradle()) {
      Set<String> tasks = declared().tasks();
      Set<String> projects = declared().projects();
      return arguments(rest, GRADLE_VALUED).stream()
          .map(task -> new Target(task, gradleTask(task, tasks, projects)));
    }
    if (("make".equals(runner) || "gmake".equals(runner)) && makefile().isPresent()) {
      Set<String> rules = declared().rules();
      return arguments(rest, MAKE_VALUED).stream()
          .filter(word -> !word.contains("="))
          .map(rule -> new Target(rule, rules.contains(rule) || known("make", rule)));
    }
    if ("npm".equals(runner)
        && rest.size() > 1
        && Set.of("run", "run-script").contains(rest.getFirst())
        && Files.isRegularFile(root.resolve("package.json"))) {
      String script = rest.get(1);
      return Stream.of(
          new Target(script, declared().scripts().contains(script) || known("npm", script)));
    }
    return Stream.empty();
  }

  private boolean gradleTask(String path, Set<String> tasks, Set<String> projects) {
    int colon = path.lastIndexOf(':');
    String task = path.substring(colon + 1);
    String project = colon <= 0 ? ":" : path.substring(0, colon);
    return (project.equals(":") || projects.contains(project))
        && (tasks.contains(task) || GRADLE_BUILT_IN.contains(task) || known("gradle", task));
  }

  private boolean known(String runner, String target) {
    return known.stream()
        .anyMatch(row -> row.runner().equals(runner) && row.target().equals(target));
  }

  private static List<String> words(String segment) {
    List<String> words =
        new ArrayList<>(
            Arrays.stream(segment.strip().split("\\s+"))
                .map(word -> word.replaceAll("^['\"]|['\"]$", ""))
                .filter(word -> !word.isEmpty())
                .toList());
    while (!words.isEmpty() && words.getFirst().matches("[A-Za-z_]\\w*=.*")) {
      words.removeFirst();
    }
    return words;
  }

  private static List<String> arguments(List<String> words, Set<String> valued) {
    List<String> kept = new ArrayList<>();
    for (int index = 0; index < words.size(); index++) {
      String word = words.get(index);
      if (word.startsWith(">") || word.startsWith("2>")) {
        break;
      }
      if (valued.contains(word)) {
        index++;
      } else if (!word.startsWith("-")) {
        kept.add(word);
      }
    }
    return kept;
  }

  private Declared declared() {
    if (declared == null) {
      declared =
          new Declared(
              makeRules(),
              gradle() ? gradleTasks() : Set.of(),
              gradle() ? gradleProjects() : Set.of(),
              Files.isRegularFile(root.resolve("package.json")) ? npmScripts() : Set.of());
    }
    return declared;
  }

  private Optional<Path> makefile() {
    return Stream.of("GNUmakefile", "makefile", "Makefile")
        .map(root::resolve)
        .filter(Files::isRegularFile)
        .findFirst();
  }

  private boolean gradle() {
    return Stream.of("settings.gradle", "settings.gradle.kts", "build.gradle", "build.gradle.kts")
        .anyMatch(name -> Files.isRegularFile(root.resolve(name)));
  }

  private Set<String> makeRules() {
    Set<String> rules = new TreeSet<>();
    makefile()
        .map(TextTargets::read)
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
        .map(TextTargets::read)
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
        .map(TextTargets::read)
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
              return name.startsWith(".") || SKIPPED.contains(name)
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
      throw new UncheckedIOException(e);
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
      throw new UncheckedIOException(e);
    }
  }

  private record Declared(
      Set<String> rules, Set<String> tasks, Set<String> projects, Set<String> scripts) {}
}
