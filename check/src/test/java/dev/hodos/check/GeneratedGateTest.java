package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.render.OrgPages;
import dev.hodos.core.org.render.Page;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GeneratedGateTest {

  private final GeneratedGate gate =
      new GeneratedGate(
          new OrgPages(TestOrgGraphBuilder.LIMITS, new FakeSpecFormat()),
          new Fragment(List.of(), List.of(), List.of()),
          "organization");

  @Test
  void pageWhoseFactChangedIsReportedStaleNamingTheFact() {
    Map<String, String> committed =
        new TestOrgGraphBuilder().shop().operation("shop-api", "Cancel").committed();
    FakeSpecTree tree = new TestOrgGraphBuilder().shop().tree(NodeKind.CONTAINER, committed);

    assertThat(gate.run(tree).findings())
        .extracting(Finding::path, Finding::message)
        .contains(
            org.assertj.core.groups.Tuple.tuple(
                "organization/business/checkout/order/facts.md",
                "generated-stale: fact `#operation:Cancel` is no longer read from the code; run"
                    + " `hodos org generate`"));
  }

  @Test
  void handEditedGeneratedPageIsReported() {
    TestOrgGraphBuilder shop = new TestOrgGraphBuilder().shop();
    Map<String, String> texts = shop.committed();
    String path = "organization/business/checkout/order/facts.md";
    texts.put(path, texts.get(path) + "\nA hand-written line.\n");

    assertThat(gate.run(shop.tree(NodeKind.CONTAINER, texts)).findings())
        .extracting(Finding::path, finding -> finding.message().substring(0, 17))
        .containsExactly(org.assertj.core.groups.Tuple.tuple(path, "generated-edited:"));
  }

  @Test
  void committedPagesEqualToTheRenderAreNotReported() {
    TestOrgGraphBuilder shop = new TestOrgGraphBuilder().shop();

    assertThat(gate.run(shop.tree(NodeKind.CONTAINER, shop.committed())).findings()).isEmpty();
  }

  @Test
  void pageWithoutTheHeaderIsOnePersonsAndNeverCompared() {
    TestOrgGraphBuilder shop = new TestOrgGraphBuilder().shop();
    Map<String, String> texts = shop.committed();
    texts.put("organization/business/checkout/order/spec.md", "# Written by a person\n");

    assertThat(gate.run(shop.tree(NodeKind.CONTAINER, texts)).findings()).isEmpty();
  }

  @Test
  void generatedPageNoFactHoldsAnyMoreIsReportedStale() {
    TestOrgGraphBuilder shop =
        new TestOrgGraphBuilder().shop().document("organization/business/gone/old/facts.md");
    Map<String, String> texts = shop.committed();
    texts.put(
        "organization/business/gone/old/facts.md", Page.MARK + "0123456789abcdef -->\n# old\n");

    assertThat(gate.run(shop.tree(NodeKind.CONTAINER, texts)).findings())
        .extracting(Finding::path)
        .containsExactly("organization/business/gone/old/facts.md");
  }

  @Test
  void treeWithNoOrganizationGivesOneNotice() {
    var result = gate.run(new TestOrgGraphBuilder().tree(NodeKind.CONTAINER, Map.of()));

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices()).hasSize(1);
  }
}
