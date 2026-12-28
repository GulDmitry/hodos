package dev.hodos.advise;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.Inline;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.Table;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

record PlacedTable(String file, Table table) {

  String place() {
    return file + ":" + table.span().firstLine();
  }

  static Stream<Edge> links(Graph graph, String file, Span lines) {
    return graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.LINKS && edge.resolved())
        .filter(edge -> edge.span().file().equals(file))
        .filter(edge ->
            edge.span().firstLine() >= lines.firstLine()
                && edge.span().firstLine() <= lines.lastLine());
  }

  static String text(List<Inline> inlines) {
    return inlines.stream()
        .map(inline ->
            switch (inline) {
              case Text written -> written.text();
              case Code code -> code.text();
              case Link link -> text(link.inlines());
              case null -> "";
            })
        .collect(Collectors.joining());
  }
}
