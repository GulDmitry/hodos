package dev.hodos.check;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Requirements {

  private Requirements() {}

  static List<Node> in(Graph graph) {
    return graph.nodes().stream().filter(node -> node.kind() == NodeKind.REQUIREMENT).toList();
  }

  static List<Line> lines(SpecTree tree, Node requirement) {
    String[] all = tree.text(requirement.span().file()).orElse("").split("\n", -1);
    return lines(all, requirement.span().firstLine(), requirement.span().lastLine());
  }

  private static List<Line> lines(String[] all, int first, int end) {
    List<Line> held = new ArrayList<>();
    for (int at = first; at <= end && at <= all.length; at++) {
      held.add(new Line(at, all[at - 1]));
    }
    return held;
  }

  /**
   * The statement lines of every requirement, up to its first scenario; the graph is read once and
   * each page's text once.
   */
  static Map<Node, List<Line>> statements(SpecTree tree, Graph graph) {
    Map<String, List<Integer>> scenarios = new HashMap<>();
    for (Node node : graph.nodes()) {
      if (node.kind() == NodeKind.SCENARIO) {
        scenarios
            .computeIfAbsent(node.span().file(), _ -> new ArrayList<>())
            .add(node.span().firstLine());
      }
    }
    Map<String, String[]> pages = new HashMap<>();
    Map<Node, List<Line>> statements = new LinkedHashMap<>();
    for (Node requirement : in(graph)) {
      Span span = requirement.span();
      int end =
          scenarios.getOrDefault(span.file(), List.of()).stream()
              .filter(first -> first > span.firstLine() && first <= span.lastLine())
              .mapToInt(first -> first - 1)
              .min()
              .orElse(span.lastLine());
      String[] all =
          pages.computeIfAbsent(span.file(), file -> tree.text(file).orElse("").split("\n", -1));
      statements.put(requirement, lines(all, span.firstLine(), end));
    }
    return statements;
  }

  record Line(int number, String text) {}
}
