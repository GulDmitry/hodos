package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.AgentLint;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class AgentsGate implements Gate {

  private static final String ID = "agents";
  private static final String CONFIGURATION = "hodos.yml";

  private final AgentLint lint;
  private final Optional<String> pin;

  public AgentsGate(AgentLint lint, Optional<String> pin) {
    this.lint = lint;
    this.pin = pin;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    AgentLint.Answer answer = lint.run();
    String linter = answer.linter();
    Stream<Finding> pinned =
        pin
            .filter(version -> !answer.stopped() && answer.failure().isEmpty())
            .filter(version -> !answer.version().equals(Optional.of(version)))
            .map(version -> unpinned(linter, version, answer))
            .stream();
    Stream<Finding> diagnosed =
        answer.diagnostics().stream()
            .sorted(
                Comparator.comparing(AgentLint.Diagnostic::path)
                    .thenComparingInt(AgentLint.Diagnostic::line)
                    .thenComparing(AgentLint.Diagnostic::rule)
                    .thenComparing(AgentLint.Diagnostic::message))
            .map(diagnostic ->
                new Finding(
                    ID,
                    diagnostic.path(),
                    diagnostic.line(),
                    diagnostic.message() + " (" + linter + " " + diagnostic.rule() + ")",
                    !diagnostic.error()));
    return new GateResult(Stream.concat(pinned, diagnosed).toList(), notices(answer));
  }

  private List<String> notices(AgentLint.Answer answer) {
    if (answer.stopped()) {
      return List.of(
          "the " + ID + " gate did not finish: " + answer.linter() + " passed its time limit");
    }
    if (answer.failure().isPresent()) {
      return List.of(
          "the "
              + ID
              + " gate did not run: "
              + answer.linter()
              + " failed: "
              + answer.failure().get());
    }
    return answer.version().isEmpty() && pin.isEmpty()
        ? List.of("the " + ID + " gate did not run: no " + answer.linter() + " on the PATH")
        : List.of();
  }

  private static Finding unpinned(String linter, String version, AgentLint.Answer answer) {
    Optional<String> ran = answer.version();
    return new Finding(
        ID,
        CONFIGURATION,
        1,
        "`agents.version` pins "
            + linter
            + " `"
            + version
            + "`, but "
            + ran.map(each -> linter + " `" + each + "` ran")
                .orElse("no " + linter + " is on the PATH"));
  }
}
