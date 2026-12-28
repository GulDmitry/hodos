package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CopyGate implements TreeGate {

  private static final String ID = "copy";

  private final List<String> locales;

  public CopyGate(List<String> locales) {
    this.locales = List.copyOf(locales);
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares every UI state a requirement names with the texts of every locale";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.UI_STATE)) {
      return new GateResult(
          List.of(), List.of("no route inventory was read, so no UI state was checked"));
    }
    Graph graph = tree.graph();
    Map<CanonicalId, Node> states =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.UI_STATE)
            .collect(Collectors.toMap(Node::id, Function.identity(), (first, _) -> first));
    Set<List<String>> held =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.COPY_KEY)
            .map(node ->
                List.of(
                    node.fields().getOrDefault(Node.LOCALE, ""),
                    node.fields().getOrDefault(Node.KEY, "")))
            .collect(Collectors.toSet());
    return GateResult.of(
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.SPECIFIES && edge.resolved())
            .map(Edge::to)
            .distinct()
            .flatMap(id -> Stream.ofNullable(states.get(id)))
            .flatMap(state ->
                locales.stream()
                    .filter(locale -> !held.contains(List.of(locale, key(state))))
                    .map(locale -> finding(state, locale)))
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static String key(Node state) {
    return state.fields().getOrDefault(Node.KEY, "");
  }

  private static Finding finding(Node state, String locale) {
    String file = state.span().file();
    return new Finding(
        ID,
        file,
        state.span().firstLine(),
        "UI state `"
            + state.id().local().map(local -> local.substring(local.indexOf(':') + 1)).orElse("")
            + "` of `"
            + file
            + "` has no text in `"
            + locale
            + "`: no `"
            + locale
            + "` catalog holds `"
            + key(state)
            + "`");
  }
}
