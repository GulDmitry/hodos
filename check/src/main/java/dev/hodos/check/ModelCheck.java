package dev.hodos.check;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Gating;
import dev.hodos.core.config.Meaning;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.finding.Precision;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.SpecTree;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class ModelCheck {

  public static final String ID = "meaning";
  public static final String PROMPT = "1";
  private static final String SHALL_NOT = "SHALL NOT";
  private static final Pattern SENTENCE = Pattern.compile("[.\\n]");
  private static final String SYSTEM =
      "You compare two requirements of one specification. Answer in one line: `contradiction:`"
          + " and why, when both cannot hold at once; `duplicate:` and why, when both state the"
          + " same rule; else `none`.";

  private final Model model;
  private final Duration within;
  private final Calibration calibration;

  public ModelCheck(Model model, Duration within, Calibration calibration) {
    this.model = model;
    this.within = within;
    this.calibration = calibration;
  }

  public GateResult run(SpecTree tree, List<Finding> decided) {
    boolean gating = gating();
    List<Finding> found =
        Pairs.of(tree.graph(), decided).stream()
            .flatMap(pair ->
                decided(body(tree, pair.first()), body(tree, pair.second()))
                    .or(() ->
                        ask(
                            label(pair.first(), body(tree, pair.first())),
                            label(pair.second(), body(tree, pair.second()))))
                    .map(verdict -> finding(pair, verdict, gating))
                    .stream())
            .toList();
    return new GateResult(
        found,
        gating
            ? List.of()
            : List.of(
                "the check `" + ID + "` is advisory: its findings leave the exit code alone"));
  }

  public Recall recall(SpecTree tree) {
    List<Boolean> found =
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .flatMap(requirement -> {
              String original = body(tree, requirement);
              return Mutants.of(original).stream()
                  .map(mutant ->
                      ask(label(requirement, original), label(requirement, mutant))
                          .filter(Verdict::contradiction)
                          .isPresent());
            })
            .toList();
    return new Recall((int) found.stream().filter(Boolean::booleanValue).count(), found.size());
  }

  private boolean gating() {
    if (!calibration.gating().sets(ID)) {
      return false;
    }
    Optional<Precision> stored =
        calibration.stored().stream()
            .filter(precision -> precision.model().equals(calibration.model()))
            .filter(precision -> PROMPT.equals(precision.prompt()))
            .findFirst();
    if (stored.isEmpty()) {
      return false;
    }
    double floor = calibration.meaning().floor();
    if (stored.get().precision() < floor) {
      throw new ConfigurationException(
          ("the check `%s` is set gating, and its stored precision %s for the model `%s` and"
                  + " prompt %s is under the floor %s")
              .formatted(ID, stored.get().precision(), calibration.model(), PROMPT, floor));
    }
    return true;
  }

  private static Optional<Verdict> decided(String first, String second) {
    return negated(first) != negated(second)
            && affirmed(first)
            && affirmed(second)
            && clause(first).equals(clause(second))
        ? Optional.of(
            new Verdict(true, "one says SHALL, the other SHALL NOT, on the same clause", true))
        : Optional.empty();
  }

  private static boolean negated(String body) {
    return body.contains(SHALL_NOT);
  }

  private static boolean affirmed(String body) {
    return body.contains("SHALL");
  }

  private static String clause(String body) {
    String after =
        negated(body)
            ? body.substring(body.indexOf(SHALL_NOT) + SHALL_NOT.length())
            : body.substring(body.indexOf("SHALL") + "SHALL".length());
    return SENTENCE.split(after, 2)[0].replaceAll("\\s+", " ").strip();
  }

  private Optional<Verdict> ask(String first, String second) {
    String answer =
        model
            .next(
                new Conversation(
                    SYSTEM,
                    List.of(new Prompt("First " + first + "\n\nSecond " + second)),
                    List.of()),
                within)
            .text()
            .strip();
    String line = answer.lines().findFirst().orElse("");
    String why = line.substring(line.indexOf(':') + 1).strip();
    String kind = line.toLowerCase(Locale.ROOT);
    if (kind.startsWith("contradiction")) {
      return Optional.of(new Verdict(true, why, false));
    }
    return kind.startsWith("duplicate")
        ? Optional.of(new Verdict(false, why, false))
        : Optional.empty();
  }

  private static String body(SpecTree tree, Node requirement) {
    int first = requirement.span().firstLine();
    return tree.text(requirement.span().file())
        .map(text ->
            text.lines()
                .skip(first - 1L)
                .limit(requirement.span().lastLine() - first + 1L)
                .collect(Collectors.joining("\n")))
        .orElse("");
  }

  private static String label(Node requirement, String body) {
    return "requirement, `" + requirement.id().value() + "`:\n" + body;
  }

  private static Finding finding(Pairs.Pair pair, Verdict verdict, boolean gating) {
    Finding finding =
        new Finding(
            ID,
            pair.first().span().file(),
            pair.first().span().firstLine(),
            "requirements `%s` and `%s` %s: %s"
                .formatted(
                    pair.first().id().value(),
                    pair.second().id().value(),
                    verdict.contradiction() ? "contradict" : "state the same rule",
                    verdict.why()));
    return gating && !verdict.rule() ? finding : finding.asAdvisory();
  }

  public record Calibration(String model, Meaning meaning, Gating gating, List<Precision> stored) {

    public Calibration {
      stored = List.copyOf(stored);
    }
  }

  public record Recall(int found, int seeded) {}

  private record Verdict(boolean contradiction, String why, boolean rule) {}
}
