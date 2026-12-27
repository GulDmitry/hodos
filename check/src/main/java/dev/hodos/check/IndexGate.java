package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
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
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class IndexGate implements Gate {

  private static final String ID = "index";
  private static final String PURPOSE = "Purpose";
  private static final int SHOWN_WORDS = 6;

  private final List<String> index;

  public IndexGate(List<String> index) {
    this.index = List.copyOf(index);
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
    Set<String> documents = Depths.documents(tree.graph());
    List<String> pages = new ArrayList<>();
    List<String> notices = new ArrayList<>();
    for (String glob : index) {
      List<String> matched =
          tree.document(glob).isPresent()
              ? List.of(glob)
              : Depths.matching(List.of(glob), documents);
      if (matched.isEmpty()) {
        notices.add("index `" + glob + "` is no page of the tree");
      }
      matched.stream().filter(page -> !pages.contains(page)).forEach(pages::add);
    }
    if (pages.isEmpty()) {
      return new GateResult(List.of(), notices);
    }
    return new GateResult(findings(tree, pages), notices);
  }

  private static List<Row> rowsCovering(
      List<String> pages, Node capability, Map<Row, List<Node>> listed, Map<Row, String> rowPage) {
    return listed.entrySet().stream()
        .filter(entry -> entry.getValue().contains(capability))
        .filter(entry -> covers(pages, rowPage.getOrDefault(entry.getKey(), ""), capability))
        .map(Map.Entry::getKey)
        .toList();
  }

  private static List<Finding> findings(SpecTree tree, List<String> pages) {
    List<Node> capabilities =
        tree.graph().nodes().stream().filter(node -> node.kind() == NodeKind.CAPABILITY).toList();
    Map<Row, List<Node>> listed = new LinkedHashMap<>();
    Map<Row, String> rowPage = new LinkedHashMap<>();
    List<Finding> found = new ArrayList<>();
    for (String page : pages) {
      rows(tree, page, capabilities, listed, rowPage, found);
    }
    capabilities.forEach(capability ->
        found.addAll(
            listing(pages, capability, rowsCovering(pages, capability, listed, rowPage), rowPage)));
    return found.stream()
        .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
        .toList();
  }

  private static boolean covers(List<String> pages, String page, Node capability) {
    List<String> owners =
        pages.stream().filter(each -> folderOf(each).isEmpty() || under(each, capability)).toList();
    return pages.size() == 1 || owners.isEmpty() || owners.contains(page);
  }

  private static boolean under(String page, Node capability) {
    return capability.span().file().startsWith(folderOf(page));
  }

  private static String folderOf(String page) {
    int slash = page.lastIndexOf('/');
    return slash < 0 ? "" : page.substring(0, slash + 1);
  }

  private static void rows(
      SpecTree tree,
      String page,
      List<Node> capabilities,
      Map<Row, List<Node>> listed,
      Map<Row, String> rowPage,
      List<Finding> found) {
    DocumentTree document = tree.document(page).orElseThrow();
    List<Edge> links =
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.LINKS)
            .filter(edge -> edge.span().file().equals(page))
            .toList();
    for (Table table : tables(document)) {
      int purpose = column(table.head()).orElseThrow();
      for (Row row : table.rows()) {
        List<Node> linked = linked(row, links, capabilities);
        if (linked.isEmpty()) {
          found.add(atRow(page, row, "row `" + shown(row) + "` of the index links no capability"));
        }
        listed.put(row, linked);
        rowPage.put(row, page);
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

  private static List<Finding> listing(
      List<String> pages, Node capability, List<Row> rows, Map<Row, String> rowPage) {
    String named = "capability `" + capability.id().value() + "` is listed by ";
    if (rows.isEmpty()) {
      String indexes =
          pages.stream().map(page -> "`" + page + "`").collect(Collectors.joining(", "));
      return List.of(
          new Finding(
              ID,
              capability.span().file(),
              capability.span().firstLine(),
              named + "no row of the index " + indexes));
    }
    String all = rows.stream().map(row -> "`" + shown(row) + "`").collect(Collectors.joining(", "));
    return Stream.of(rows.getFirst())
        .filter(_ -> rows.size() > 1)
        .map(first ->
            atRow(rowPage.getOrDefault(first, ""), first, named + rows.size() + " rows: " + all))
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
