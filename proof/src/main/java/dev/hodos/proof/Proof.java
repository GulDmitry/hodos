package dev.hodos.proof;

import dev.hodos.core.finding.Mutant;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.port.TestRun;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Proof {

  private static final String SYSTEM =
      "You write one mutant: a unified diff in git's format over the files given, breaking the"
          + " scenario given and nothing else, still compiling. Answer with the diff alone.";
  private static final String FENCE = "```";

  private final Model model;
  private final TestRun tests;
  private final Duration within;

  public Proof(Model model, TestRun tests, Duration within) {
    this.model = model;
    this.tests = tests;
    this.within = within;
  }

  public Result run(SpecTree tree, List<Mutant> stored) {
    TestRun.Report clean = tests.run("");
    if (clean.ending() != TestRun.Ending.RAN) {
      throw new ProofException("the tests do not compile or run on the unmutated tree");
    }
    if (!clean.failed().isEmpty()) {
      throw new ProofException(
          "a test fails on the unmutated tree: `"
              + String.join("`, `", clean.failed())
              + "`; proof needs every test green first");
    }
    Graph graph = tree.graph();
    Map<String, Mutant> kept =
        stored.stream()
            .collect(Collectors.toMap(Mutant::scenario, Function.identity(), (one, _) -> one));
    List<Judged> judged =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.SCENARIO)
            .sorted(Comparator.comparing(Node::span))
            .flatMap(scenario ->
                Anchors.files(graph, scenario).stream()
                    .map(files -> judge(tree, graph, scenario, files, kept)))
            .toList();
    long scenarios =
        graph.nodes().stream().filter(node -> node.kind() == NodeKind.SCENARIO).count();
    return new Result(judged, (int) scenarios - judged.size());
  }

  private Judged judge(
      SpecTree tree, Graph graph, Node scenario, Set<String> files, Map<String, Mutant> kept) {
    String text = Anchors.lines(tree, scenario.span());
    Mutant mutant =
        Optional.ofNullable(kept.get(scenario.id().value()))
            .filter(each -> each.text().equals(text))
            .orElseGet(() ->
                new Mutant(scenario.id().value(), text, written(tree, graph, scenario, files)));
    List<String> paths = tests.paths(mutant.diff());
    if (paths.isEmpty() || !files.containsAll(paths)) {
      return new Judged(
          scenario,
          Verdict.INCONCLUSIVE,
          mutant,
          List.of(),
          "the diff changes no file or one outside the scenario's code anchors");
    }
    TestRun.Report report = tests.run(mutant.diff());
    List<String> failed = report.failed();
    Verdict verdict = verdict(report, failed, Anchors.tagged(graph, scenario));
    return new Judged(scenario, verdict, mutant, failed, why(report.ending(), verdict));
  }

  private static Verdict verdict(TestRun.Report report, List<String> failed, Set<String> own) {
    if (report.ending() != TestRun.Ending.RAN) {
      return Verdict.INCONCLUSIVE;
    }
    if (failed.isEmpty()) {
      return Verdict.UNPINNED;
    }
    return failed.stream().anyMatch(own::contains) ? Verdict.PINNED : Verdict.MISLINKED;
  }

  private static String why(TestRun.Ending ending, Verdict verdict) {
    return switch (ending) {
      case RAN -> verdict.meaning();
      case NOT_APPLIED -> "the mutant does not apply";
      case NOT_COMPILED -> "the mutant does not compile";
      case TIMED_OUT -> "the tests ran past `proof.time-limit`";
    };
  }

  private String written(SpecTree tree, Graph graph, Node scenario, Set<String> files) {
    Node requirement = Anchors.requirement(graph, scenario).orElseThrow();
    String prompt =
        "Requirement:\n"
            + Anchors.lines(tree, requirement.span())
            + "\n\nScenario to break:\n"
            + Anchors.lines(tree, scenario.span())
            + files.stream()
                .sorted()
                .map(file -> "\n\nFile `" + file + "`:\n" + tree.text(file).orElse(""))
                .collect(Collectors.joining());
    String answer =
        model.next(new Conversation(SYSTEM, List.of(new Prompt(prompt)), List.of()), within).text();
    return answer.contains(FENCE)
        ? answer
            .lines()
            .dropWhile(line -> !line.startsWith(FENCE))
            .skip(1)
            .takeWhile(line -> !line.startsWith(FENCE))
            .collect(Collectors.joining("\n"))
        : answer;
  }

  public record Result(List<Judged> judged, int planned) {

    public Result {
      judged = List.copyOf(judged);
    }
  }

  public record Judged(
      Node scenario, Verdict verdict, Mutant mutant, List<String> failed, String why) {

    public Judged {
      failed = List.copyOf(failed);
    }
  }
}
