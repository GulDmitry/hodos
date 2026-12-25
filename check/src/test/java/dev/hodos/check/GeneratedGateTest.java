package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.org.render.Limits;
import dev.hodos.core.org.render.OrgPages;
import dev.hodos.core.org.render.Page;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GeneratedGateTest {

  private static final Limits LIMITS = new Limits(200, 400, 1000, 20);
  private final GeneratedGate gate =
      new GeneratedGate(LIMITS, new Fragment(List.of(), List.of(), List.of()), "organization");

  @Test
  void pageWhoseFactChangedIsReportedStaleNamingTheFact() {
    Graph before = shop().operation("shop-api", "Cancel").build();
    Graph after = shop().build();

    assertThat(gate.run(tree(after, committed(before))).findings())
        .extracting(Finding::path, Finding::message)
        .contains(
            org.assertj.core.groups.Tuple.tuple(
                "organization/business/checkout/order/facts.md",
                "generated-stale: fact `#operation:Cancel` is no longer read from the code; run"
                    + " `hodos org generate`"));
  }

  @Test
  void handEditedGeneratedPageIsReported() {
    Graph graph = shop().build();
    Map<String, String> texts = committed(graph);
    String path = "organization/business/checkout/order/facts.md";
    texts.put(path, texts.get(path) + "\nA hand-written line.\n");

    assertThat(gate.run(tree(graph, texts)).findings())
        .extracting(Finding::path, finding -> finding.message().substring(0, 17))
        .containsExactly(org.assertj.core.groups.Tuple.tuple(path, "generated-edited:"));
  }

  @Test
  void committedPagesEqualToTheRenderAreNotReported() {
    Graph graph = shop().build();

    assertThat(gate.run(tree(graph, committed(graph))).findings()).isEmpty();
  }

  @Test
  void pageWithoutTheHeaderIsAPersonsAndNeverCompared() {
    Graph graph = shop().build();
    Map<String, String> texts = committed(graph);
    texts.put("organization/business/checkout/order/spec.md", "# Written by a person\n");

    assertThat(gate.run(tree(graph, texts)).findings()).isEmpty();
  }

  @Test
  void generatedPageNoFactHoldsAnyMoreIsReportedStale() {
    Graph graph = shop().document("organization/business/gone/old/facts.md").build();
    Map<String, String> texts = committed(graph);
    texts.put(
        "organization/business/gone/old/facts.md", Page.MARK + "0123456789abcdef -->\n# old\n");

    assertThat(gate.run(tree(graph, texts)).findings())
        .extracting(Finding::path)
        .containsExactly("organization/business/gone/old/facts.md");
  }

  @Test
  void treeWithNoOrganizationGivesOneNotice() {
    var result = gate.run(tree(new TestOrgGraphBuilder().build(), Map.of()));

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices()).hasSize(1);
  }

  private static TestOrgGraphBuilder shop() {
    return new TestOrgGraphBuilder()
        .container("shop-api", "Api", "Checkout")
        .entity("shop-api", "Order")
        .operation("shop-api", "Place");
  }

  private static Map<String, String> committed(Graph graph) {
    Map<String, String> texts = new HashMap<>();
    for (Page page : new OrgPages(LIMITS).generate(graph).pages()) {
      texts.put("organization/" + page.path(), page.text());
    }
    return texts;
  }

  private static FakeSpecTree tree(Graph graph, Map<String, String> texts) {
    return new FakeSpecTree(
        graph, Set.of(), Set.of(NodeKind.CONTAINER), Map.of(), Map.copyOf(texts));
  }
}
