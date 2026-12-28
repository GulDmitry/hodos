package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.layer.FieldFact;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class FieldTypeConflicts {

  private FieldTypeConflicts() {}

  static Stream<Finding> of(Graph graph) {
    return Realisations.of(graph, node -> node.fields().containsKey(FieldFact.TYPE))
        .entrySet()
        .stream()
        .filter(concept ->
            concept.getValue().stream()
                    .map(each -> each.node().fields().get(FieldFact.TYPE))
                    .distinct()
                    .count()
                > 1)
        .map(concept -> typeConflict(concept.getKey(), concept.getValue()));
  }

  private static Finding typeConflict(String concept, List<Realisations.Realisation> realisations) {
    Realisations.Realisation last = realisations.getLast();
    return new Finding(
        FieldsGate.ID,
        last.node().span().file(),
        last.node().span().firstLine(),
        "field `"
            + concept
            + "` is "
            + realisations.stream()
                .map(each ->
                    each.node().fields().get(FieldFact.TYPE) + " in mount `" + each.mount() + "`")
                .collect(Collectors.joining(" and ")));
  }
}
