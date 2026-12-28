package dev.hodos.core.change;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The nodes of one kind two revisions hold, matched by canonical id only: a node only the later
 * holds is added, one only the earlier holds removed, one both hold with another fingerprint
 * changed. A rename counts only where the later revision records it; no match is ever guessed.
 */
public final class GraphDiff {

  private final NodeKind kind;

  public GraphDiff(NodeKind kind) {
    this.kind = kind;
  }

  public List<Change> compare(SpecTree before, SpecTree after) {
    SortedMap<CanonicalId, Node> earlier = nodes(before);
    SortedMap<CanonicalId, Node> later = nodes(after);
    Map<CanonicalId, CanonicalId> renamed = renames(after, earlier, later);
    Fingerprints was = new Fingerprints(before);
    Fingerprints is = new Fingerprints(after);
    List<Change> changes = new ArrayList<>();
    later.forEach((id, node) -> changes.addAll(classify(id, node, earlier, renamed, was, is)));
    earlier.keySet().stream()
        .filter(id -> !later.containsKey(id) && !renamed.containsValue(id))
        .forEach(id -> changes.add(new Change(Change.Kind.REMOVED, id)));
    changes.sort(Comparator.comparing(Change::id).thenComparing(Change::kind));
    return List.copyOf(changes);
  }

  private static List<Change> classify(
      CanonicalId id,
      Node node,
      Map<CanonicalId, Node> earlier,
      Map<CanonicalId, CanonicalId> renamed,
      Fingerprints was,
      Fingerprints is) {
    if (renamed.containsKey(id)) {
      return List.of(new Change(Change.Kind.RENAMED, id, Optional.of(renamed.get(id))));
    }
    if (!earlier.containsKey(id)) {
      return List.of(new Change(Change.Kind.ADDED, id));
    }
    return was.of(earlier.get(id)).equals(is.of(node))
        ? List.of()
        : List.of(new Change(Change.Kind.CHANGED, id));
  }

  private SortedMap<CanonicalId, Node> nodes(SpecTree tree) {
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() == kind)
        .collect(Collectors.toMap(Node::id, Function.identity(), (one, _) -> one, TreeMap::new));
  }

  private static Map<CanonicalId, CanonicalId> renames(
      SpecTree after, SortedMap<CanonicalId, Node> earlier, SortedMap<CanonicalId, Node> later) {
    return after.graph().edges().stream()
        .filter(edge -> later.containsKey(edge.to()) && !earlier.containsKey(edge.to()))
        .flatMap(edge ->
            Optional.ofNullable(edge.attributes().get(Edge.RENAMED_FROM))
                .map(CanonicalId::new)
                .filter(earlier.keySet()::contains)
                .map(from -> Map.entry(edge.to(), from))
                .stream())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (one, _) -> one));
  }
}
