package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class ReferencesGate implements PageGate {

  private static final String ID = "references";

  private final Set<String> allowed;

  public ReferencesGate(Set<String> allowed) {
    this.allowed = Set.copyOf(allowed);
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree, String path) {
    return GateResult.of(
        tree.page(path).diagnostics().stream()
            .filter(diagnostic -> !allowed.contains(diagnostic.subject()))
            .flatMap(diagnostic -> finding(diagnostic).stream())
            .toList());
  }

  private static Optional<Finding> finding(Diagnostic diagnostic) {
    Span mention = diagnostic.spans().getFirst();
    return problem(diagnostic.code(), diagnostic.spans().subList(1, diagnostic.spans().size()))
        .map(problem ->
            new Finding(
                ID,
                mention.file(),
                mention.firstLine(),
                "reference `" + diagnostic.subject() + "` " + problem));
  }

  private static Optional<String> problem(String code, List<Span> declarations) {
    return switch (code) {
      case "dangling-reference" -> Optional.of("resolves to no node");
      case "ambiguous-reference" ->
          Optional.of(
              "resolves to "
                  + declarations.size()
                  + " declarations: "
                  + declarations.stream().map(Span::file).collect(Collectors.joining(", ")));
      case null, default -> Optional.empty();
    };
  }
}
