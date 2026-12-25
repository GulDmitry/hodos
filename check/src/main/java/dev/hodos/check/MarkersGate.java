package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Prose;
import dev.hodos.core.tree.Text;
import java.util.Comparator;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class MarkersGate implements Gate {

  private static final String ID = "markers";

  private final List<String> markers;

  public MarkersGate(List<String> markers) {
    this.markers = List.copyOf(markers);
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (markers.isEmpty()) {
      return new GateResult(
          List.of(), List.of("the profile declares no marker, so no page was read for one"));
    }
    Pattern marker =
        Pattern.compile(
            "(?<![\\w\\[?])(?:"
                + markers.stream().map(Pattern::quote).collect(Collectors.joining("|"))
                + ")(?![\\w?])");
    List<Node> nodes = tree.graph().nodes();
    return GateResult.of(
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .flatMap(node -> tree.document(node.span().file()).stream())
            .flatMap(Prose::of)
            .flatMap(List::stream)
            .filter(Text.class::isInstance)
            .map(Text.class::cast)
            .flatMap(text -> found(text, marker, nodes))
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Stream<Finding> found(Text text, Pattern marker, List<Node> nodes) {
    return marker.matcher(text.text()).results().map(match -> finding(text, match, nodes));
  }

  private static Finding finding(Text text, MatchResult match, List<Node> nodes) {
    String before = text.text().substring(0, match.start());
    int line = text.span().firstLine() + (int) before.chars().filter(c -> c == '\n').count();
    String holder =
        nodes.stream()
            .filter(node ->
                node.span().file().equals(text.span().file())
                    && node.span().firstLine() <= line
                    && line <= node.span().lastLine())
            .min(Comparator.comparingInt(node -> node.span().lastLine() - node.span().firstLine()))
            .map(node -> node.id().value())
            .orElse(text.span().file());
    return new Finding(
        ID,
        text.span().file(),
        line,
        "marker `" + match.group() + "` in `" + holder + "` is unresolved");
  }
}
