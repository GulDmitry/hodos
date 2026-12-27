package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.org.DraftMarkers;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A drafted requirement cites the facts it rests on, and every one exists. A requirement still
 * under the draft marker is not accepted; a person accepts it with {@code hodos org accept}.
 */
public final class EvidenceGate implements Gate {

  private static final String ID = "evidence";
  private static final Pattern CITED = Pattern.compile("`([^`]+)`");

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Set<String> held = new HashSet<>();
    graph.nodes().forEach(node -> held.add(node.id().value()));
    List<Finding> found = new ArrayList<>();
    for (Node requirement : Requirements.in(graph)) {
      List<String> cited = new ArrayList<>();
      boolean drafted = false;
      int at = requirement.span().firstLine();
      for (Requirements.Line line : Requirements.lines(tree, requirement)) {
        String text = line.text().strip();
        if (text.contains(DraftMarkers.DRAFT)) {
          drafted = true;
          at = line.number();
          found.add(
              finding(
                  requirement,
                  line.number(),
                  "the requirement is an unaccepted draft; accept it with `hodos org accept` or"
                      + " delete it"));
        }
        if (text.startsWith("<!-- " + DraftMarkers.CITES)) {
          drafted = true;
          Matcher fact = CITED.matcher(text);
          while (fact.find()) {
            cited.add(fact.group(1));
          }
        }
      }
      if (drafted && cited.isEmpty()) {
        found.add(finding(requirement, at, "the drafted requirement cites no fact"));
      }
      for (String fact : cited) {
        if (!held.contains(fact)) {
          found.add(
              finding(
                  requirement,
                  requirement.span().firstLine(),
                  "the requirement cites `" + fact + "`, which no layer of this tree holds"));
        }
      }
    }
    found.sort(Comparator.comparing(Finding::path).thenComparingInt(Finding::line));
    return GateResult.of(found);
  }

  private static Finding finding(Node requirement, int line, String message) {
    return new Finding(ID, requirement.span().file(), line, message);
  }
}
