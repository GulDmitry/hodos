package dev.hodos.core.change;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import org.junit.jupiter.api.Test;

class ImpactTest {

  private final Impact impact = new Impact();

  @Test
  void aTouchedFileDeclaringTheNamedSymbolImpactsTheRequirementNamingIt() {
    assertThat(
            impact.of(
                new TestRevisionBuilder()
                    .node("#code:Ledger", NodeKind.CODE_SYMBOL, "src/Ledger.java")
                    .edge("pay#requirement:charge", EdgeKind.MENTIONS, "#code:Ledger", "Ledger")
                    .edge("#code:Ledger", EdgeKind.REALIZES, "pay#requirement:post", "post")
                    .tree(),
                List.of("src/Ledger.java")))
        .containsExactly(
            new Impacted(new CanonicalId("pay#requirement:charge"), "names `Ledger`"),
            new Impacted(new CanonicalId("pay#requirement:post"), "realized by `Ledger`"));
  }

  @Test
  void aTouchedSymbolImpactsTheRequirementNamingIt() {
    assertThat(
            impact.of(
                new TestRevisionBuilder()
                    .node("#code:Ledger", NodeKind.CODE_SYMBOL, "src/Ledger.java")
                    .edge("pay#requirement:charge", EdgeKind.MENTIONS, "#code:Ledger", "Ledger")
                    .tree(),
                List.of("Ledger")))
        .containsExactly(new Impacted(new CanonicalId("pay#requirement:charge"), "names `Ledger`"));
  }

  @Test
  void aTouchedFileUnderTheGovernsGlobImpactsItsCapability() {
    assertThat(
            impact.of(
                new TestRevisionBuilder()
                    .edge("pay#capability:pay", EdgeKind.GOVERNS, "#glob:src/pay/**", "src/pay/**")
                    .tree(),
                List.of("src/pay/Card.java", "src/other/Map.java")))
        .containsExactly(
            new Impacted(
                new CanonicalId("pay#capability:pay"),
                "governs `src/pay/**`, matching `src/pay/Card.java`"));
  }

  @Test
  void aTouchedPageImpactsTheNodesLinkingIt() {
    assertThat(
            impact.of(
                new TestRevisionBuilder()
                    .edge("README.md", EdgeKind.LINKS, "docs/pay.md#card", "docs/pay.md#card")
                    .tree(),
                List.of("docs/pay.md")))
        .containsExactly(new Impacted(new CanonicalId("README.md"), "links `docs/pay.md`"));
  }

  @Test
  void aTouchedFileNothingNamesImpactsNothing() {
    assertThat(
            impact.of(
                new TestRevisionBuilder()
                    .node("#code:Ledger", NodeKind.CODE_SYMBOL, "src/Ledger.java")
                    .edge("pay#requirement:charge", EdgeKind.MENTIONS, "#code:Ledger", "Ledger")
                    .tree(),
                List.of("src/Other.java")))
        .isEmpty();
  }

  @Test
  void aTouchedPageHoldingRequirementOtherNodesNameDoesNotImpactThem() {
    assertThat(
            impact.of(
                new TestRevisionBuilder()
                    .requirement("pay#requirement:post", "docs/pay.md", 1, 1)
                    .edge("pay#requirement:charge", EdgeKind.MENTIONS, "pay#requirement:post", "x")
                    .tree(),
                List.of("docs/pay.md")))
        .isEmpty();
  }
}
