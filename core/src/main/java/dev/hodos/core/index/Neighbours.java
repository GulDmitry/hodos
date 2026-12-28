package dev.hodos.core.index;

import dev.hodos.core.graph.EdgeKind;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class Neighbours {

  private static final int CHUNK = 256;
  private static final Comparator<Hop> ORDER =
      Comparator.comparing((Hop hop) -> hop.kind().label())
          .thenComparing(Hop::other)
          .thenComparing(Hop::direction);

  private final IndexReads reads;

  public Neighbours(IndexReads reads) {
    this.reads = reads;
  }

  public String answer(String id, Optional<EdgeKind> kind) {
    return String.join("", lines(id, kind, 0, Integer.MAX_VALUE));
  }

  /**
   * Lines {@code from} to {@code from + most - 1} of the whole answer, each ending in a newline.
   */
  public List<String> lines(String id, Optional<EdgeKind> kind, int from, int most) {
    List<IndexEdge> edges = new ArrayList<>();
    List<IndexEdge> chunk;
    do {
      chunk = reads.edges(id, kind, edges.size(), CHUNK);
      edges.addAll(chunk);
    } while (chunk.size() == CHUNK);
    return edges.stream()
        .flatMap(edge ->
            Stream.of(
                new Hop(edge.kind(), "out", edge.from().equals(id) ? edge.to() : ""),
                new Hop(edge.kind(), "in", edge.to().equals(id) ? edge.from() : "")))
        .filter(hop -> reads.node(hop.other()).isPresent())
        .distinct()
        .sorted(ORDER)
        .skip(from)
        .limit(most)
        .map(hop -> hop.kind().label() + " " + hop.direction() + " " + hop.other() + "\n")
        .toList();
  }

  private record Hop(EdgeKind kind, String direction, String other) {}
}
