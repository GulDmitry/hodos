package dev.hodos.rules;

import java.io.IOException;
import java.io.Reader;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.snakeyaml.engine.v2.api.LoadSettings;
import org.snakeyaml.engine.v2.api.lowlevel.Compose;
import org.snakeyaml.engine.v2.comments.CommentLine;
import org.snakeyaml.engine.v2.nodes.MappingNode;
import org.snakeyaml.engine.v2.nodes.Node;
import org.snakeyaml.engine.v2.nodes.NodeTuple;
import org.snakeyaml.engine.v2.nodes.ScalarNode;
import org.snakeyaml.engine.v2.nodes.SequenceNode;

final class Workflows {

  private final Path directory =
      Path.of(System.getProperty("hodos.root")).resolve(".github/workflows");

  List<Job> jobs() {
    List<NamedNode> nodes = jobNodes().toList();
    Map<String, List<String>> needs =
        nodes.stream()
            .collect(
                Collectors.toMap(
                    NamedNode::where,
                    job ->
                        value(job.node(), "needs")
                            .map(node ->
                                node instanceof SequenceNode sequence
                                    ? sequence.getValue().stream()
                                        .map(item ->
                                            job.file() + ": " + ((ScalarNode) item).getValue())
                                        .toList()
                                    : List.of(job.file() + ": " + ((ScalarNode) node).getValue()))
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

  private static Map<String, String> scalars(MappingNode mapping, String key) {
    return value(mapping, key).stream()
        .flatMap(node -> ((MappingNode) node).getValue().stream())
        .collect(
            Collectors.toMap(
                tuple -> ((ScalarNode) tuple.getKeyNode()).getValue(),
                tuple -> ((ScalarNode) tuple.getValueNode()).getValue(),
                (first, _) -> first,
                TreeMap::new));
  }

  private static Stream<MappingNode> stepNodes(MappingNode job) {
    return value(job, "steps").stream()
        .flatMap(steps -> ((SequenceNode) steps).getValue().stream())
        .map(MappingNode.class::cast);
  }

  List<Step> steps() {
    return jobNodes()
        .flatMap(job ->
            Stream.concat(
                uses(job.where(), job.node()).stream(),
                stepNodes(job.node()).flatMap(step -> uses(job.where(), step).stream())))
        .toList();
  }

  private Optional<Step> uses(String job, MappingNode step) {
    return value(step, "uses")
        .map(uses -> {
          String action = ((ScalarNode) uses).getValue();
          String comment =
              uses.getInLineComments().stream()
                  .map(CommentLine::getValue)
                  .collect(Collectors.joining())
                  .strip();
          return new Step(job + ": " + scalar(step, "name").orElse(action), action, comment);
        });
  }

  private Stream<NamedNode> jobNodes() {
    try (Stream<Path> files = Files.list(directory)) {
      return files.filter(file -> file.toString().matches(".*\\.ya?ml")).sorted().toList().stream()
          .flatMap(file ->
              value(compose(file), "jobs").stream()
                  .flatMap(jobs -> ((MappingNode) jobs).getValue().stream())
                  .map(job ->
                      new NamedNode(
                          file.getFileName().toString(),
                          ((ScalarNode) job.getKeyNode()).getValue(),
                          (MappingNode) job.getValueNode())));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list the workflows in " + directory, e);
    }
  }

  private static MappingNode compose(Path file) {
    try (Reader reader = Files.newBufferedReader(file)) {
      return (MappingNode)
          new Compose(LoadSettings.builder().setParseComments(true).build())
              .composeReader(reader)
              .orElseThrow();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the workflow " + file, e);
    }
  }

  private static Optional<String> scalar(MappingNode mapping, String key) {
    return value(mapping, key).map(node -> ((ScalarNode) node).getValue());
  }

  private static Optional<Node> value(MappingNode mapping, String key) {
    return mapping.getValue().stream()
        .filter(tuple -> key.equals(((ScalarNode) tuple.getKeyNode()).getValue()))
        .map(NodeTuple::getValueNode)
        .findFirst();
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

    static JobStep of(MappingNode step) {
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

  private record NamedNode(String file, String id, MappingNode node) {
    String where() {
      return file + ": " + id;
    }
  }
}
