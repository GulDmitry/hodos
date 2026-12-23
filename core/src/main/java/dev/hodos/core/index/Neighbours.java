package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Neighbours {

  private static final Comparator<Hop> ORDER =
      Comparator.comparing((Hop hop) -> hop.kind().label())
          .thenComparing(Hop::other)
          .thenComparing(Hop::direction);

  private final Index index;

  public Neighbours(Index index) {
    this.index = index;
  }

  public String answer(String id, Optional<EdgeKind> kind) {
    Set<String> nodes = index.nodes().stream().map(IndexNode::id).collect(Collectors.toSet());
    return index.edges().stream()
        .filter(edge -> kind.map(edge.kind()::equals).orElse(true))
        .flatMap(edge ->
            Stream.of(
                new Hop(edge.kind(), "out", edge.from().equals(id) ? edge.to() : ""),
                new Hop(edge.kind(), "in", edge.to().equals(id) ? edge.from() : "")))
        .filter(hop -> nodes.contains(hop.other()))
        .distinct()
        .sorted(ORDER)
        .map(hop -> hop.kind().label() + " " + hop.direction() + " " + hop.other() + "\n")
        .collect(Collectors.joining());
  }

  private record Hop(EdgeKind kind, String direction, String other) {}
}
