package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Plain;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class IndexGate implements Gate {

  private static final String ID = "index";
  private static final String PURPOSE = "Purpose";
  private static final int SHOWN_WORDS = 6;

  private final Optional<String> index;

  public IndexGate(Optional<String> index) {
    this.index = index;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    if (index.isEmpty()) {
      return new GateResult(
          List.of(),
          List.of("no index page is configured, so no capability was checked against one"));
    }
    String page = index.get();
    return tree.document(page)
        .map(document -> GateResult.of(findings(tree, page, document)))
        .orElseGet(() ->
            new GateResult(List.of(), List.of("index `" + page + "` is no page of the tree")));
  }

  private static List<Finding> findings(SpecTree tree, String page, DocumentTree document) {
    List<Node> capabilities =
        tree.graph().nodes().stream().filter(node -> node.kind() == NodeKind.CAPABILITY).toList();
    List<Edge> links =
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.LINKS)
            .filter(edge -> edge.span().file().equals(page))
            .toList();
    Map<Row, List<Node>> listed = new LinkedHashMap<>();
    List<Finding> found = new ArrayList<>();
    for (Table table : tables(document)) {
      int purpose = column(table.head()).orElseThrow();
      for (Row row : table.rows()) {
        List<Node> linked = linked(row, links, capabilities);
        if (linked.isEmpty()) {
          found.add(atRow(page, row, "row `" + shown(row) + "` of the index links no capability"));
        }
        listed.put(row, linked);
        Optional.of(purpose)
            .filter(column -> column < row.cells().size())
            .map(column -> Plain.text(row.cells().get(column).inlines()))
            .ifPresent(written ->
                linked.stream()
                    .filter(capability -> drifted(capability, written))
                    .forEach(capability ->
                        found.add(
                            atRow(
                                page,
                                row,
                                "row of capability `"
                                    + capability.id().value()
                                    + "` holds a Purpose other than its spec's"))));
      }
    }
    capabilities.forEach(capability ->
        found.addAll(
            listing(
                page,
                capability,
                listed.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(capability))
                    .map(Map.Entry::getKey)
                    .toList())));
    return found.stream()
        .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
        .toList();
  }

  private static List<Table> tables(DocumentTree document) {
    return document.blocks().stream()
        .filter(Table.class::isInstance)
        .map(Table.class::cast)
        .filter(table -> column(table.head()).isPresent())
        .toList();
  }

  private static Optional<Integer> column(Row head) {
    List<Cell> cells = head.cells();
    return IntStream.range(0, cells.size())
        .filter(column -> PURPOSE.equals(Plain.text(cells.get(column).inlines())))
        .boxed()
        .findFirst();
  }

  private static List<Node> linked(Row row, List<Edge> links, List<Node> capabilities) {
    List<String> files =
        links.stream()
            .filter(edge -> edge.span().firstLine() >= row.span().firstLine())
            .filter(edge -> edge.span().firstLine() <= row.span().lastLine())
            .map(edge -> edge.to().scope())
            .toList();
    return capabilities.stream()
        .filter(capability -> files.contains(capability.span().file()))
        .toList();
  }

  private static boolean drifted(Node capability, String written) {
    return Optional.ofNullable(capability.fields().get("purpose"))
        .filter(purpose -> !purpose.replace('\n', ' ').equals(written))
        .isPresent();
  }

  private static List<Finding> listing(String page, Node capability, List<Row> rows) {
    String named = "capability `" + capability.id().value() + "` is listed by ";
    if (rows.isEmpty()) {
      return List.of(
          new Finding(
              ID,
              capability.span().file(),
              capability.span().firstLine(),
              named + "no row of the index `" + page + "`"));
    }
    String all = rows.stream().map(row -> "`" + shown(row) + "`").collect(Collectors.joining(", "));
    return Stream.of(rows.getFirst())
        .filter(_ -> rows.size() > 1)
        .map(first -> atRow(page, first, named + rows.size() + " rows: " + all))
        .toList();
  }

  private static String shown(Row row) {
    List<String> words = List.of(Plain.text(row).split("\\s+"));
    return words.size() <= SHOWN_WORDS
        ? String.join(" ", words)
        : String.join(" ", words.subList(0, SHOWN_WORDS)) + " …";
  }

  private static Finding atRow(String page, Row row, String message) {
    return new Finding(ID, page, row.span().firstLine(), message);
  }
}
