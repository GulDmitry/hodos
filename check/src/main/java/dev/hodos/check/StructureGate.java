package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import java.util.stream.Collectors;

public final class StructureGate implements TreeGate {

  private static final String ID = "structure";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "a diagnostic can name a file that holds no page, which no page lists";
  }

  @Override
  public GateResult run(SpecTree tree) {
    return GateResult.of(
        tree.graph().diagnostics().stream()
            .flatMap(diagnostic -> finding(diagnostic).stream())
            .toList());
  }

  private static Optional<Finding> finding(Diagnostic diagnostic) {
    Span first = diagnostic.spans().getFirst();
    String subject = "`" + diagnostic.subject() + "`";
    return problem(diagnostic)
        .map(problem ->
            new Finding(ID, first.file(), first.firstLine(), problem.formatted(subject)));
  }

  private static Optional<String> problem(Diagnostic diagnostic) {
    return switch (diagnostic.code()) {
      case "duplicate-id" ->
          Optional.of(
              "id %s is declared "
                  + diagnostic.spans().size()
                  + " times: "
                  + diagnostic.spans().stream().map(Span::file).collect(Collectors.joining(", ")));
      case "range-owner" ->
          Optional.of(
              "id %s is declared outside the file owning its range"
                  + diagnostic.spans().stream()
                      .skip(1)
                      .map(span -> ", " + span.file())
                      .collect(Collectors.joining()));
      case "unmatched-structure" ->
          Optional.of("structure %s is claimed by no node rule and no ignore rule");
      case "field-target" -> Optional.of("field value %s names no node of a kind its rule targets");
      case null, default -> Optional.empty();
    };
  }
}
