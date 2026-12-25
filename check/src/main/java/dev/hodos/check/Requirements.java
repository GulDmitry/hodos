package dev.hodos.check;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.List;

final class Requirements {

  record Line(int number, String text) {}

  private Requirements() {}

  static List<Node> in(Graph graph) {
    return graph.nodes().stream().filter(node -> node.kind() == NodeKind.REQUIREMENT).toList();
  }

  static List<Line> lines(SpecTree tree, Node requirement) {
    return lines(tree, requirement, requirement.span().lastLine());
  }

  static List<Line> statement(SpecTree tree, Node requirement) {
    int end =
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.SCENARIO)
            .filter(node -> node.span().file().equals(requirement.span().file()))
            .filter(node -> node.span().firstLine() > requirement.span().firstLine())
            .filter(node -> node.span().firstLine() <= requirement.span().lastLine())
            .mapToInt(node -> node.span().firstLine() - 1)
            .min()
            .orElse(requirement.span().lastLine());
    return lines(tree, requirement, end);
  }

  private static List<Line> lines(SpecTree tree, Node requirement, int end) {
    String[] all = tree.text(requirement.span().file()).orElse("").split("\n", -1);
    List<Line> held = new ArrayList<>();
    for (int at = requirement.span().firstLine(); at <= end && at <= all.length; at++) {
      held.add(new Line(at, all[at - 1]));
    }
    return held;
  }
}
