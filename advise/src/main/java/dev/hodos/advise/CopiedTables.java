package dev.hodos.advise;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class CopiedTables {

  private static final int SHARED_PAGES = 3;

  private CopiedTables() {}

  static Stream<Recommendation> of(Graph graph, List<PlacedTable> tables) {
    Map<String, List<PlacedTable>> same = new TreeMap<>();
    tables.forEach(table -> {
      SortedSet<String> pages = linked(graph, table);
      if (pages.size() >= SHARED_PAGES) {
        same.computeIfAbsent(String.join("\n", pages), _ -> new ArrayList<>()).add(table);
      }
    });
    return same.values().stream()
        .filter(group -> group.stream().map(PlacedTable::file).distinct().count() > 1)
        .map(group -> copied(graph, group));
  }

  private static Recommendation copied(Graph graph, List<PlacedTable> group) {
    List<String> copies =
        group.stream()
            .sorted(
                Comparator.comparingLong((PlacedTable table) -> -inbound(graph, table.file()))
                    .thenComparing(PlacedTable::file))
            .map(PlacedTable::place)
            .toList();
    return new Recommendation(
        OneSourceRecommender.KIND,
        copies,
        "generate "
            + copies.stream()
                .skip(1)
                .map(copy -> "the table at `" + copy + "`")
                .collect(Collectors.joining(", "))
            + " from the one at `"
            + copies.getFirst()
            + "`: each links the same "
            + linked(graph, group.getFirst()).size()
            + " pages",
        List.of(),
        OneSourceRecommender.EVIDENCE);
  }

  private static SortedSet<String> linked(Graph graph, PlacedTable table) {
    return PlacedTable.links(graph, table.file(), table.table().span())
        .map(edge -> edge.to().scope())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static long inbound(Graph graph, String file) {
    return graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.LINKS && edge.resolved())
        .filter(edge -> edge.to().scope().equals(file) && !edge.span().file().equals(file))
        .count();
  }
}
