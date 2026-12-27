package dev.hodos.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

final class Workflows {

  // Jackson drops comments: a step's version comment is read from the text of its `uses:` line.
  private static final Pattern USES_LINE =
      Pattern.compile("^\\s*(?:-\\s+)?uses:\\s*(\\S+)\\s*(?:#\\s*(.*?))?\\s*$");

  private final Path directory =
      Path.of(System.getProperty("hodos.root")).resolve(".github/workflows");
  private final YAMLMapper mapper = YAMLMapper.builder().build();

  List<Job> jobs() {
    List<NamedNode> nodes = files().flatMap(file -> jobNodes(file, tree(file))).toList();
    Map<String, List<String>> needs =
        nodes.stream()
            .collect(
                Collectors.toMap(
                    NamedNode::where,
                    job ->
                        value(job.node(), "needs")
                            .map(node ->
                                node.isArray()
                                    ? node.values().stream()
                                        .map(item -> job.file() + ": " + item.asString())
                                        .toList()
                                    : List.of(job.file() + ": " + node.asString()))
                            .orElse(List.of())));
    return nodes.stream()
        .filter(job -> value(job.node(), "uses").isEmpty())
        .map(job ->
            new Job(
                job.file(),
                job.id(),
                scalar(job.node(), "timeout-minutes").orElse(""),
                upstream(job.where(), needs),
                scalar(job.node(), "continue-on-error").orElse(""),
                scalar(job.node(), "if").orElse(""),
                scalars(job.node(), "permissions"),
                stepNodes(job.node()).map(JobStep::of).toList()))
        .toList();
  }

  private static Set<String> upstream(String job, Map<String, List<String>> needs) {
    Set<String> reached = new TreeSet<>();
    Deque<String> toWalk = new ArrayDeque<>(needs.get(job));
    while (!toWalk.isEmpty()) {
      String next = toWalk.pop();
      if (reached.add(next.substring(next.indexOf(": ") + 2))) {
        toWalk.addAll(needs.get(next));
      }
    }
    return reached;
  }

  private static Map<String, String> scalars(JsonNode mapping, String key) {
    return value(mapping, key).stream()
        .flatMap(node -> node.properties().stream())
        .collect(
            Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().asString(),
                (first, _) -> first,
                TreeMap::new));
  }

  private static Stream<JsonNode> stepNodes(JsonNode job) {
    return value(job, "steps").stream().flatMap(steps -> steps.values().stream());
  }

  List<Step> steps() {
    return files()
        .flatMap(file -> {
          List<Matcher> lines = usesLines(file);
          List<Step> steps =
              jobNodes(file, tree(file))
                  .flatMap(job ->
                      Stream.concat(
                          uses(job.where(), job.node()).stream(),
                          stepNodes(job.node()).flatMap(step -> uses(job.where(), step).stream())))
                  .toList();
          return IntStream.range(0, steps.size())
              .mapToObj(index -> withComment(steps.get(index), lines.get(index), file));
        })
        .toList();
  }

  private static Step withComment(Step step, Matcher line, Path file) {
    if (!step.uses().equals(line.group(1))) {
      throw new IllegalStateException(
          "The uses lines of " + file + " and its parsed steps differ at " + step.uses());
    }
    return new Step(step.where(), step.uses(), Optional.ofNullable(line.group(2)).orElse(""));
  }

  private static List<Matcher> usesLines(Path file) {
    try {
      return Files.readAllLines(file).stream()
          .map(USES_LINE::matcher)
          .filter(Matcher::matches)
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the workflow " + file, e);
    }
  }

  private static Optional<Step> uses(String job, JsonNode step) {
    return value(step, "uses")
        .map(uses ->
            new Step(
                job + ": " + scalar(step, "name").orElse(uses.asString()), uses.asString(), ""));
  }

  private Stream<Path> files() {
    try (Stream<Path> files = Files.list(directory)) {
      return files.filter(file -> file.toString().matches(".*\\.ya?ml")).sorted().toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list the workflows in " + directory, e);
    }
  }

  private static Stream<NamedNode> jobNodes(Path file, JsonNode workflow) {
    return value(workflow, "jobs").stream()
        .flatMap(jobs -> jobs.properties().stream())
        .map(job -> new NamedNode(file.getFileName().toString(), job.getKey(), job.getValue()));
  }

  private JsonNode tree(Path file) {
    try {
      return mapper.readTree(Files.readString(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the workflow " + file, e);
    }
  }

  private static Optional<String> scalar(JsonNode mapping, String key) {
    return value(mapping, key).map(JsonNode::asString);
  }

  private static Optional<JsonNode> value(JsonNode mapping, String key) {
    return Optional.of(mapping.path(key)).filter(node -> !node.isMissingNode());
  }

  record Job(
      String file,
      String id,
      String timeoutMinutes,
      Set<String> upstream,
      String continueOnError,
      String condition,
      Map<String, String> permissions,
      List<JobStep> steps) {

    String where() {
      return file + ": " + id;
    }

    List<String> runs() {
      return steps.stream().map(JobStep::run).filter(run -> !run.isEmpty()).toList();
    }

    String fetchDepth() {
      return steps.stream()
          .filter(step -> step.uses().startsWith("actions/checkout@"))
          .map(step -> step.with().getOrDefault("fetch-depth", ""))
          .collect(Collectors.joining());
    }
  }

  record JobStep(
      String id,
      String uses,
      String run,
      String continueOnError,
      Map<String, String> with,
      Map<String, String> env) {

    static JobStep of(JsonNode step) {
      return new JobStep(
          scalar(step, "id").orElse(""),
          scalar(step, "uses").orElse(""),
          scalar(step, "run").orElse(""),
          scalar(step, "continue-on-error").orElse(""),
          scalars(step, "with"),
          scalars(step, "env"));
    }
  }

  record Step(String where, String uses, String comment) {}

  private record NamedNode(String file, String id, JsonNode node) {
    String where() {
      return file + ": " + id;
    }
  }
}
