package dev.hodos.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;

final class WorkflowSteps {

  // Jackson drops comments: a step's version comment is read from the text of its `uses:` line.
  private static final Pattern USES_LINE =
      Pattern.compile("^\\s*(?:-\\s+)?uses:\\s*(\\S+)\\s*(?:#\\s*(.*?))?\\s*$");

  private final Workflows workflows;

  WorkflowSteps(Workflows workflows) {
    this.workflows = workflows;
  }

  List<Workflows.Step> steps() {
    return workflows.files().flatMap(this::commented).toList();
  }

  private Stream<Workflows.Step> commented(Path file) {
    List<Matcher> lines = usesLines(file);
    List<Workflows.Step> steps =
        Workflows.jobNodes(file, workflows.tree(file))
            .flatMap(job ->
                Stream.concat(
                    uses(job.where(), job.node()).stream(),
                    Workflows.stepNodes(job.node())
                        .flatMap(step -> uses(job.where(), step).stream())))
            .toList();
    return IntStream.range(0, steps.size())
        .mapToObj(index -> withComment(steps.get(index), lines.get(index), file));
  }

  private static Workflows.Step withComment(Workflows.Step step, Matcher line, Path file) {
    if (!step.uses().equals(line.group(1))) {
      throw new IllegalStateException(
          "The uses lines of " + file + " and its parsed steps differ at " + step.uses());
    }
    return new Workflows.Step(
        step.where(), step.uses(), Optional.ofNullable(line.group(2)).orElse(""));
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

  private static Optional<Workflows.Step> uses(String job, JsonNode step) {
    return Workflows.value(step, "uses")
        .map(uses ->
            new Workflows.Step(
                job + ": " + Workflows.scalar(step, "name").orElse(uses.asString()),
                uses.asString(),
                ""));
  }
}
