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
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class FieldsGate implements TreeGate {

  private static final String ID = "fields";

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it compares every field a requirement names with the schema and the entity";
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (!tree.kinds().contains(NodeKind.FIELD)) {
      return new GateResult(
          List.of(), List.of("no schema or entity was read, so no field was checked"));
    }
    Graph graph = tree.graph();
    Map<CanonicalId, Node> fields =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.FIELD)
            .collect(Collectors.toMap(Node::id, Function.identity(), (one, _) -> one));
    Map<Mention, List<Edge>> mentions =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.SPECIFIES)
            .filter(edge -> FieldFact.layer(edge.to()).isPresent())
            .collect(Collectors.groupingBy(Mention::of));
    return GateResult.of(
        Stream.concat(
                mentions.entrySet().stream()
                    .flatMap(
                        mention -> findings(mention.getKey(), mention.getValue(), fields, tree)),
                mounted(graph))
            .distinct()
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList());
  }

  private static Stream<Finding> findings(
      Mention at, List<Edge> edges, Map<CanonicalId, Node> fields, SpecTree tree) {
    List<Node> held =
        edges.stream()
            .map(Edge::to)
            .filter(fields::containsKey)
            .map(fields::get)
            .sorted(Comparator.comparing(Node::span))
            .toList();
    return Stream.of(
            missing(at, edges, fields),
            nullability(at, held, line(tree, at.span())),
            families(at, held))
        .flatMap(Function.identity());
  }

  private static Stream<Finding> mounted(Graph graph) {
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
        ID,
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

  private static Stream<Finding> missing(
      Mention at, List<Edge> edges, Map<CanonicalId, Node> fields) {
    List<String> lacking =
        edges.stream()
            .filter(edge -> !fields.containsKey(edge.to()))
            .map(edge -> FieldFact.layer(edge.to()).orElse(""))
            .distinct()
            .sorted()
            .toList();
    return lacking.isEmpty()
        ? Stream.empty()
        : Stream.of(
            at.finding(
                "field `"
                    + at.word()
                    + "` of `"
                    + at.requirement().value()
                    + "` is held by no "
                    + String.join(" and no ", lacking)));
  }

  private static Stream<Finding> nullability(Mention at, List<Node> held, String line) {
    Optional<Boolean> stated = StatedNullability.of(line);
    return stated.stream()
        .flatMap(optional ->
            held.stream()
                .filter(node ->
                    node.fields().containsKey(FieldFact.NULLABLE)
                        && Boolean.parseBoolean(node.fields().get(FieldFact.NULLABLE)) != optional)
                .map(node -> contradicted(at, optional, node)));
  }

  private static Finding contradicted(Mention at, boolean optional, Node node) {
    return at.finding(
        "field `"
            + at.word()
            + (optional ? "` may be empty in `" : "` is required in `")
            + at.requirement().value()
            + (optional ? "` and is NOT NULL in `" : "` and nullable in `")
            + node.span().file()
            + "`");
  }

  private static Stream<Finding> families(Mention at, List<Node> held) {
    List<Node> typed =
        held.stream().filter(node -> node.fields().containsKey(FieldFact.TYPE)).toList();
    long kinds = typed.stream().map(node -> node.fields().get(FieldFact.TYPE)).distinct().count();
    return kinds < 2
        ? Stream.empty()
        : Stream.of(
            at.finding(
                "field `"
                    + at.word()
                    + "` is "
                    + typed.stream()
                        .map(node ->
                            node.fields().get(FieldFact.TYPE) + " in `" + node.span().file() + "`")
                        .collect(Collectors.joining(" and "))));
  }

  private static String line(SpecTree tree, Span span) {
    return tree.text(span.file())
        .flatMap(text -> text.lines().skip(span.firstLine() - 1L).findFirst())
        .orElse("");
  }

  private record Mention(CanonicalId requirement, String word, Span span) {

    static Mention of(Edge edge) {
      return new Mention(edge.from(), edge.reference(), edge.span());
    }

    Finding finding(String message) {
      return new Finding(ID, span.file(), span.firstLine(), message);
    }
  }
}
