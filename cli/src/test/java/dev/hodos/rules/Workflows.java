package dev.hodos.rules;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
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
    return jobNodes()
        .filter(job -> value(job.node(), "uses").isEmpty())
        .map(job ->
            new Job(
                job.where(),
                scalar(job.node(), "timeout-minutes").orElse(""),
                stepNodes(job.node()).flatMap(step -> scalar(step, "run").stream()).toList(),
                stepNodes(job.node())
                    .filter(step -> scalar(step, "uses").orElse("").startsWith("actions/checkout@"))
                    .flatMap(step -> value(step, "with").stream())
                    .flatMap(with -> scalar((MappingNode) with, "fetch-depth").stream())
                    .collect(Collectors.joining())))
        .toList();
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
                          file.getFileName() + ": " + ((ScalarNode) job.getKeyNode()).getValue(),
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

  record Job(String where, String timeoutMinutes, List<String> runs, String fetchDepth) {}

  record Step(String where, String uses, String comment) {}

  private record NamedNode(String where, MappingNode node) {}
}
