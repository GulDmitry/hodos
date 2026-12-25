package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Prose;
import dev.hodos.core.tree.Text;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class SmellsGate implements Gate {

  private static final String ID = "smells";

  private final SortedMap<String, List<String>> smells;

  public SmellsGate(SortedMap<String, List<String>> smells) {
    this.smells = Collections.unmodifiableSortedMap(new TreeMap<>(smells));
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (smells.values().stream().allMatch(List::isEmpty)) {
      return new GateResult(
          List.of(), List.of("the profile declares no smell, so no requirement was read for one"));
    }
    List<Node> requirements = of(tree, NodeKind.REQUIREMENT);
    List<Node> scenarios = of(tree, NodeKind.SCENARIO);
    return GateResult.of(
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .flatMap(node -> tree.document(node.span().file()).stream())
            .flatMap(Prose::of)
            .flatMap(List::stream)
            .filter(Text.class::isInstance)
            .map(Text.class::cast)
            .filter(text -> scenarios.stream().noneMatch(scenario -> within(text.span(), scenario)))
            .flatMap(text ->
                requirements.stream()
                    .filter(requirement -> within(text.span(), requirement))
                    .findFirst()
                    .stream()
                    .flatMap(requirement -> found(text, requirement)))
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private Stream<Finding> found(Text text, Node requirement) {
    return smells.entrySet().stream()
        .flatMap(smell -> smell.getValue().stream().map(word -> Map.entry(smell.getKey(), word)))
        .filter(smell -> holds(text.text(), smell.getValue()))
        .map(smell ->
            new Finding(
                    ID,
                    text.span().file(),
                    text.span().firstLine(),
                    smell.getKey()
                        + " `"
                        + smell.getValue()
                        + "` in `"
                        + requirement.id().value()
                        + "`")
                .asAdvisory());
  }

  private static boolean holds(String text, String word) {
    return Pattern.compile(
            "(?<![\\w])" + Pattern.quote(word) + "(?![\\w])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
        .matcher(text)
        .find();
  }

  private static List<Node> of(SpecTree tree, NodeKind kind) {
    return tree.graph().nodes().stream().filter(node -> node.kind() == kind).toList();
  }

  private static boolean within(Span span, Node node) {
    return node.span().file().equals(span.file())
        && node.span().firstLine() <= span.firstLine()
        && span.firstLine() <= node.span().lastLine();
  }
}
