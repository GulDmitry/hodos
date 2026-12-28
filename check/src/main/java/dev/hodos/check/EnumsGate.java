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
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class EnumsGate implements TreeGate {

  private static final String ID = "enums";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares the values of one concept across the layers that hold it";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.FIELD)) {
      return new GateResult(
          List.of(),
          List.of("no schema, entity or API schema was read, so no value set was checked"));
    }
    Graph graph = tree.graph();
    Map<CanonicalId, Node> fields =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.FIELD)
            .collect(Collectors.toMap(Node::id, Function.identity(), (one, _) -> one));
    Map<Line, List<Edge>> lines =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.SPECIFIES)
            .filter(edge -> FieldFact.layer(edge.to()).isPresent())
            .collect(Collectors.groupingBy(edge -> new Line(edge.from(), edge.span())));
    return GateResult.of(
        Stream.concat(
                lines.entrySet().stream()
                    .flatMap(line -> compared(line.getKey().span(), line.getValue(), fields, tree)),
                mounted(graph))
            .distinct()
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Stream<Finding> compared(
      Span at, List<Edge> edges, Map<CanonicalId, Node> fields, SpecTree tree) {
    List<ValueSet> sets = new ArrayList<>();
    List<String> stated = StatedValues.of(line(tree, at));
    if (!stated.isEmpty()) {
      sets.add(new ValueSet(edges.getFirst().reference(), at, folded(stated)));
    }
    edges.stream()
        .flatMap(edge ->
            Optional.ofNullable(fields.get(edge.to())).stream()
                .map(node ->
                    new ValueSet(edge.reference(), node.span(), folded(FieldFact.valuesOf(node)))))
        .filter(set -> !set.values().isEmpty())
        .sorted(Comparator.comparing(ValueSet::span))
        .forEach(sets::add);
    return sets.stream().findFirst().stream()
        .flatMap(first ->
            sets.stream()
                .skip(1)
                .filter(set -> !set.values().equals(first.values()))
                .map(set -> new Finding(ID, at.file(), at.firstLine(), set.against(first))));
  }

  private static Stream<Finding> mounted(Graph graph) {
    return Realisations.of(graph, node -> !FieldFact.valuesOf(node).isEmpty()).entrySet().stream()
        .flatMap(concept -> disagreements(concept.getKey(), concept.getValue()));
  }

  private static Stream<Finding> disagreements(
      String concept, List<Realisations.Realisation> realisations) {
    Realisations.Realisation first = realisations.getFirst();
    return realisations.stream()
        .skip(1)
        .filter(other ->
            !folded(FieldFact.valuesOf(other.node()))
                .equals(folded(FieldFact.valuesOf(first.node()))))
        .map(other -> disagreement(concept, first, other));
  }

  private static Finding disagreement(
      String concept, Realisations.Realisation first, Realisations.Realisation other) {
    return new Finding(
        ID,
        other.node().span().file(),
        other.node().span().firstLine(),
        new ValueSet(concept, other.node().span(), folded(FieldFact.valuesOf(other.node())))
            .against(
                new ValueSet(
                    concept, first.node().span(), folded(FieldFact.valuesOf(first.node()))),
                "mount `" + other.mount() + "`",
                "mount `" + first.mount() + "`"));
  }

  private static SortedSet<String> folded(Collection<String> values) {
    return values.stream()
        .map(value -> value.toLowerCase(Locale.ROOT))
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static String line(SpecTree tree, Span span) {
    return tree.text(span.file())
        .flatMap(text -> text.lines().skip(span.firstLine() - 1L).findFirst())
        .orElse("");
  }

  private record Line(CanonicalId requirement, Span span) {}

  private record ValueSet(String word, Span span, SortedSet<String> values) {

    String against(ValueSet first) {
      return against(first, "", "");
    }

    String against(ValueSet first, String ownMount, String firstMount) {
      List<String> parts = new ArrayList<>();
      differing(first.values, values).ifPresent(missing -> parts.add(missing + " missing"));
      differing(values, first.values).ifPresent(extra -> parts.add(extra + " extra"));
      return "values of `"
          + word
          + "` in "
          + (ownMount.isEmpty() ? "" : ownMount + ", ")
          + "`"
          + span.file()
          + "` differ from "
          + (firstMount.isEmpty() ? "" : firstMount + ", ")
          + "`"
          + first.span.file()
          + "`: "
          + String.join("; ", parts);
    }

    private static Optional<String> differing(SortedSet<String> from, SortedSet<String> without) {
      List<String> left = from.stream().filter(value -> !without.contains(value)).toList();
      return left.isEmpty()
          ? Optional.empty()
          : Optional.of(
              left.stream().map(value -> "`" + value + "`").collect(Collectors.joining(", ")));
    }
  }
}
