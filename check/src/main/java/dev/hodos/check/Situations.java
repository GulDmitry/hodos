package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Situations {

  private final Map<CanonicalId, List<Edge>> mentions;

  Situations(Graph graph) {
    mentions =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.MENTIONS)
            .collect(Collectors.groupingBy(Edge::from));
  }

  Optional<String> of(Node scenario) {
    List<Optional<String>> clauses =
        Stream.of("given", "when")
            .map(clause -> resolved(Machines.field(scenario, clause), scenario.id()))
            .toList();
    return clauses.stream().allMatch(Optional::isPresent)
        ? Optional.of(clauses.stream().map(Optional::orElseThrow).collect(Collectors.joining("\n")))
        : Optional.empty();
  }

  private Optional<String> resolved(String clause, CanonicalId scenario) {
    Map<String, Edge> held =
        mentions.getOrDefault(scenario, List.of()).stream()
            .filter(edge -> StateNames.words(List.of(edge.text()), 0).matcher(clause).find())
            .collect(Collectors.toMap(Edge::text, Function.identity(), (one, _) -> one));
    if (held.values().stream().anyMatch(edge -> !edge.resolved())) {
      return Optional.empty();
    }
    Map<String, String> targets =
        held.values().stream().collect(Collectors.toMap(Edge::text, edge -> edge.to().value()));
    String replaced =
        held.isEmpty()
            ? clause
            : StateNames.words(held.keySet(), 0)
                .matcher(clause)
                .replaceAll(match ->
                    Matcher.quoteReplacement(targets.getOrDefault(match.group(), match.group())));
    return Optional.of(Clauses.normal(replaced));
  }
}
