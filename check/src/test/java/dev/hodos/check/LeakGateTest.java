package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LeakGateTest {

  @Test
  void termOfTheIgnoredFileFoundInAnotherCaseNamesPageLineAndTerm() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md", "notes", "usage").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(),
            Map.of("docs/a.md", "# Notes\n\nBuilt for acme first.\n```\nAcmeCorp\n```\n"));

    assertThat(new LeakGate("leak-terms.local.txt", List.of(" ACME ", "")).run(tree).findings())
        .containsExactly(
            new Finding("leaks", "docs/a.md", 3, "term `acme` of leak-terms.local.txt is named"),
            new Finding("leaks", "docs/a.md", 5, "term `acme` of leak-terms.local.txt is named"));
  }

  @Test
  void termInsideLongerWordIsNotNamedAndTermAtWordStartIs() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(),
            Map.of("docs/a.md", "Pinned xabc-bom.\nSee ABC-7 in /home/x.\n"));

    assertThat(new LeakGate("terms.txt", List.of("bc-", "abc-", "/home/")).run(tree).findings())
        .containsExactly(
            new Finding("leaks", "docs/a.md", 2, "term `abc-` of terms.txt is named"),
            new Finding("leaks", "docs/a.md", 2, "term `/home/` of terms.txt is named"));
  }

  @Test
  void absentTermsFileGivesNothingAndSaysItRanWithoutTerms() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(),
            Map.of("docs/a.md", "Built for acme first.\n"));

    assertThat(new LeakGate("leak-terms.local.txt", List.of()).run(tree))
        .extracting("findings", "notices")
        .containsExactly(
            List.of(),
            List.of(
                "the leak gate ran without terms: `leak-terms.local.txt` holds none or is absent"));
  }

  @Test
  void theGateIsNamedLeaks() {
    assertThat(new LeakGate("terms.txt", List.of()).id()).isEqualTo("leaks");
  }
}
