package dev.hodos.adapter.targets;

import dev.hodos.core.config.Commands.KnownTarget;
import dev.hodos.core.port.BuildTargets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class TextTargets implements BuildTargets {

  private final Set<String> gradle = Set.of("./gradlew", "gradlew", "gradle", "gradlew.bat");
  private final Set<String> gradleValued =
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
  private final Set<String> makeValued = Set.of("-f", "--file");
  private final Set<String> elsewhere =
      Set.of("-p", "--project-dir", "--include-build", "-C", "--directory");
  private final Set<String> gradleBuiltIn =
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
  private static final Pattern MAKERS = Pattern.compile("g?make");
  private static final Pattern RUNS = Pattern.compile("run(-script)?");

  private final BuildDeclarations declarations;
  private final List<KnownTarget> known;

  public TextTargets(Path root, List<KnownTarget> known) {
    this.declarations = new BuildDeclarations(root);
    this.known = List.copyOf(known);
  }

  @Override
  public boolean holdsBuildFile() {
    return declarations.makefile().isPresent()
        || declarations.gradle()
        || declarations.hasPackageFile();
  }

  @Override
  public List<Target> named(String line) {
    String placeheld = line.replaceAll("<[^>]*>", "<placeholder>");
    return Arrays.stream(placeheld.split("&&|\\|\\||;|\\|"))
        .map(ShellWords::words)
        .flatMap(this::targets)
        .toList();
  }

  private Stream<Target> targets(List<String> words) {
    if (words.isEmpty() || words.stream().anyMatch(elsewhere::contains)) {
      return Stream.empty();
    }
    String runner = words.getFirst();
    List<String> rest = words.subList(1, words.size());
    if (gradle.contains(runner) && declarations.gradle()) {
      return gradleTargets(rest);
    }
    if (MAKERS.matcher(runner).matches() && declarations.makefile().isPresent()) {
      return makeTargets(rest);
    }
    if ("npm".equals(runner) && declarations.hasPackageFile()) {
      return npmTargets(rest);
    }
    return Stream.empty();
  }

  private Stream<Target> gradleTargets(List<String> rest) {
    Set<String> tasks = declarations.declared().tasks();
    Set<String> projects = declarations.declared().projects();
    return ShellWords.arguments(rest, gradleValued).stream()
        .map(task -> new Target(task, gradleTask(task, tasks, projects)));
  }

  private Stream<Target> makeTargets(List<String> rest) {
    Set<String> rules = declarations.declared().rules();
    return ShellWords.arguments(rest, makeValued).stream()
        .filter(word -> !word.contains("="))
        .map(rule -> new Target(rule, rules.contains(rule) || known("make", rule)));
  }

  private Stream<Target> npmTargets(List<String> rest) {
    if (rest.size() < 2 || !RUNS.matcher(rest.getFirst()).matches()) {
      return Stream.empty();
    }
    String script = rest.get(1);
    return Stream.of(
        new Target(
            script, declarations.declared().scripts().contains(script) || known("npm", script)));
  }

  private boolean gradleTask(String path, Set<String> tasks, Set<String> projects) {
    int colon = path.lastIndexOf(':');
    String task = path.substring(colon + 1);
    String project = colon <= 0 ? ":" : path.substring(0, colon);
    boolean inProject = ":".equals(project) || projects.contains(project);
    boolean exists = tasks.contains(task) || gradleBuiltIn.contains(task);
    return inProject && (exists || known("gradle", task));
  }

  private boolean known(String runner, String target) {
    return known.stream()
        .anyMatch(row -> runner.equals(row.runner()) && target.equals(row.target()));
  }
}
