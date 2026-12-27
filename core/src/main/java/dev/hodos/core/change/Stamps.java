package dev.hodos.core.change;

import dev.hodos.core.finding.Stamp;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * The links a review stamps, each at its span: every resolved {@code tests}, {@code realizes} and
 * {@code specifies} link, its specification end the node it points at, and every resolved mention
 * of a code symbol, its specification end the requirement naming it. A link whose source file the
 * exemption holds is left out.
 */
public final class Stamps {

  private final Predicate<String> exempt;

  public Stamps(Predicate<String> exempt) {
    this.exempt = exempt;
  }

  public SortedMap<Stamp, Span> of(SpecTree tree) {
    Map<CanonicalId, Node> nodes =
        tree.graph().nodes().stream()
            .collect(Collectors.toMap(Node::id, Function.identity(), (one, _) -> one));
    Fingerprints fingerprints = new Fingerprints(tree);
    SortedMap<Stamp, Span> stamps = new TreeMap<>();
    tree.graph().edges().stream()
        .filter(Edge::resolved)
        .filter(edge -> !exempt.test(edge.span().file()))
        .forEach(edge ->
            specification(edge, nodes)
                .flatMap(end -> Optional.ofNullable(nodes.get(end)))
                .ifPresent(end ->
                    stamps.putIfAbsent(
                        new Stamp(
                            edge.from().value(),
                            edge.kind().label(),
                            edge.to().value(),
                            fingerprints.of(end)),
                        edge.span())));
    return stamps;
  }

  private static Optional<CanonicalId> specification(Edge edge, Map<CanonicalId, Node> nodes) {
    return switch (edge.kind()) {
      case TESTS, REALIZES -> Optional.of(edge.to());
      case SPECIFIES ->
          Optional.of(
              Optional.ofNullable(nodes.get(edge.from()))
                      .filter(node -> node.kind() == NodeKind.REQUIREMENT)
                      .isPresent()
                  ? edge.from()
                  : edge.to());
      case MENTIONS ->
          edge.to().local().orElse("").startsWith("code:")
              ? Optional.of(edge.from())
              : Optional.empty();
      default -> Optional.empty();
    };
  }
}
