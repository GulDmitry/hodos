package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * A requirement of a business store speaks of the business, so it names no instance, environment,
 * host or queue of the deployment. Advisory until its precision is measured, unless set gating.
 */
public final class LayerSeparationGate implements Gate {

  private static final String ID = "layers";
  private static final Pattern BUSINESS = Pattern.compile("(^|/)business/[^/]+/");

  private final boolean gating;

  public LayerSeparationGate(boolean gating) {
    this.gating = gating;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Map<String, String> deployment = deployment(graph);
    if (deployment.isEmpty()) {
      return new GateResult(
          List.of(), List.of("the tree holds no deployment model, so no requirement was judged"));
    }
    List<Finding> found = new ArrayList<>();
    for (Node requirement : Requirements.in(graph)) {
      if (BUSINESS.matcher(requirement.span().file()).find()) {
        for (Requirements.Line line : Requirements.lines(tree, requirement)) {
          deployment.forEach((term, kind) -> judge(requirement, line, term, kind, found));
        }
      }
    }
    found.sort(Comparator.comparing(Finding::path).thenComparingInt(Finding::line));
    return GateResult.of(found);
  }

  private void judge(
      Node requirement, Requirements.Line line, String term, String kind, List<Finding> found) {
    if (Pattern.compile("(?<![\\w-])" + Pattern.quote(term) + "(?![\\w-])")
        .matcher(line.text())
        .find()) {
      Finding finding =
          new Finding(
              ID,
              requirement.span().file(),
              line.number(),
              "a business requirement names the "
                  + kind
                  + " `"
                  + term
                  + "`; the infrastructure store of its system holds it");
      found.add(gating ? finding : finding.asAdvisory());
    }
  }

  private static Map<String, String> deployment(Graph graph) {
    Map<String, String> terms = new TreeMap<>();
    for (Node node : graph.nodes()) {
      if (node.kind() == NodeKind.INSTANCE) {
        String local = node.id().local().orElse("");
        String[] path = local.substring(local.indexOf(':') + 1).split("/");
        terms.put(String.join("/", path), "instance");
        for (int at = path.length - 2; at >= 0; at--) {
          terms.put(path[at], at == 0 ? "environment" : "host");
        }
      }
      for (String field : Arrays.asList("publishes", "listens")) {
        String queue = node.fields().get(field);
        if (queue != null && !queue.isBlank()) {
          terms.put(queue, "queue");
        }
      }
    }
    return terms;
  }
}
