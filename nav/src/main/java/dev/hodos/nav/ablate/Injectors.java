package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.stream.Collectors;

public final class Injectors {

  private Injectors() {}

  public static List<Injector> all() {
    return List.of(
        new BrokenLink(),
        new Orphan(),
        new Deeper(),
        new AmbiguousText(),
        new Retitled("duplicate-title", NodeKind.REQUIREMENT),
        new Oversized(),
        new NoScenario(),
        new Retitled("two-meaning-term", NodeKind.TERM),
        new Vague());
  }

  public static Injector named(String defect) {
    return all().stream()
        .filter(each -> each.defect().equals(defect))
        .findFirst()
        .orElseThrow(() ->
            new CaseException(
                "no defect class `"
                    + defect
                    + "`; one of: "
                    + all().stream().map(Injector::defect).collect(Collectors.joining(", "))));
  }

  static List<Edge> links(SpecTree tree) {
    return tree.graph().edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.LINKS && edge.resolved())
        .toList();
  }
}
