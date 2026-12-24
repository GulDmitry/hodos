package dev.hodos.advise;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.Row;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class CountColumns {

  private CountColumns() {}

  static Stream<Recommendation> of(Graph graph, PlacedTable table) {
    List<Cell> head = table.table().head().cells();
    return IntStream.range(0, head.size())
        .boxed()
        .flatMap(column -> {
          String name = PlacedTable.text(head.get(column).inlines()).strip();
          List<String> rows =
              counted(name).stream()
                  .flatMap(kind ->
                      table.table().rows().stream()
                          .flatMap(row -> drift(graph, table.file(), row, column, kind).stream()))
                  .toList();
          return rows.isEmpty() ? Stream.empty() : Stream.of(generated(table, name, rows));
        });
  }

  private static Optional<NodeKind> counted(String name) {
    return Arrays.stream(NodeKind.values())
        .filter(kind -> name.equalsIgnoreCase(kind.name().replace('_', '-') + "s"))
        .findFirst();
  }

  private static Recommendation generated(PlacedTable table, String name, List<String> rows) {
    return new Recommendation(
        OneSourceRecommender.KIND,
        List.of(table.place()),
        "generate the `"
            + name
            + "` column of the table at `"
            + table.place()
            + "` from the graph: "
            + String.join("; ", rows),
        List.of(),
        OneSourceRecommender.EVIDENCE);
  }

  private static Optional<String> drift(
      Graph graph, String file, Row row, int column, NodeKind kind) {
    String said =
        column < row.cells().size()
            ? PlacedTable.text(row.cells().get(column).inlines()).strip()
            : "";
    return PlacedTable.links(graph, file, row.span())
        .map(edge -> edge.to().scope())
        .findFirst()
        .filter(_ -> said.matches("\\d+"))
        .flatMap(page -> {
          long count =
              graph.nodes().stream()
                  .filter(node -> node.kind() == kind && node.span().file().equals(page))
                  .count();
          return BigInteger.valueOf(count).equals(new BigInteger(said))
              ? Optional.empty()
              : Optional.of("`" + page + "` says " + said + ", the graph counts " + count);
        });
  }
}
