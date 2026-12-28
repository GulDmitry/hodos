package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CopyGateTest {

  private final CopyGate gate = new CopyGate(List.of("en", "de"));

  @Test
  void stateWithKeyOnlyInEnIsReportedNamingTheStateAndDe() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .node("checkout#requirement:a-failed-payment-is-shown", NodeKind.REQUIREMENT)
                .uiState(
                    "payment-failed",
                    new Span("ui/routes.yaml", 3, 3),
                    "/checkout",
                    "checkout.failed")
                .copyKey("en", "checkout.failed", new Span("i18n/en.json", 3, 3))
                .copyKey("de", "checkout.paid", new Span("i18n/de.json", 3, 3))
                .specifies(
                    "checkout#requirement:a-failed-payment-is-shown",
                    new Span("specs/checkout/spec.md", 9, 9),
                    "#ui-state:payment-failed",
                    "payment-failed")
                .build(),
            Set.of(),
            Set.of(NodeKind.UI_STATE, NodeKind.COPY_KEY),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "copy",
                "ui/routes.yaml",
                3,
                "UI state `payment-failed` of `ui/routes.yaml` has no text in `de`: no `de` catalog"
                    + " holds `checkout.failed`"));
  }

  @ParameterizedTest
  @CsvSource({
    "MENTIONS, #ui-state:payment-failed",
    "SPECIFIES, checkout#requirement:a-failed-payment-is-shown"
  })
  void edgeSpecifyingNoUiStateReportsNothing(EdgeKind kind, String target) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .node("checkout#requirement:a-failed-payment-is-shown", NodeKind.REQUIREMENT)
                .uiState(
                    "payment-failed",
                    new Span("ui/routes.yaml", 3, 3),
                    "/checkout",
                    "checkout.failed")
                .copyKey("en", "checkout.failed", new Span("i18n/en.json", 3, 3))
                .edge(
                    new Edge(
                        new CanonicalId("checkout#requirement:a-failed-payment-is-shown"),
                        kind,
                        new CanonicalId(target),
                        new Span("specs/checkout/spec.md", 9, 9),
                        "payment-failed",
                        "payment-failed"))
                .build(),
            Set.of(),
            Set.of(NodeKind.UI_STATE, NodeKind.COPY_KEY),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void stateWithKeyInEveryConfiguredLocaleReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .node("checkout#requirement:a-failed-payment-is-shown", NodeKind.REQUIREMENT)
                .uiState(
                    "payment-failed",
                    new Span("ui/routes.yaml", 3, 3),
                    "/checkout",
                    "checkout.failed")
                .copyKey("en", "checkout.failed", new Span("i18n/en.json", 3, 3))
                .copyKey("de", "checkout.failed", new Span("i18n/de.json", 3, 3))
                .specifies(
                    "checkout#requirement:a-failed-payment-is-shown",
                    new Span("specs/checkout/spec.md", 9, 9),
                    "#ui-state:payment-failed",
                    "payment-failed")
                .build(),
            Set.of(),
            Set.of(NodeKind.UI_STATE, NodeKind.COPY_KEY),
            Map.of(),
            Map.of());

    GateResult result = gate.run(tree);

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices()).isEmpty();
  }

  @Test
  void catalogKeyNoStateUsesReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .uiState(
                    "payment-failed",
                    new Span("ui/routes.yaml", 3, 3),
                    "/checkout",
                    "checkout.failed")
                .copyKey("en", "checkout.unused", new Span("i18n/en.json", 4, 4))
                .build(),
            Set.of(),
            Set.of(NodeKind.UI_STATE, NodeKind.COPY_KEY),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void treeWithNoRouteInventoryGivesOneNoticeAndNoFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestLayerBuilder()
                .copyKey("en", "checkout.failed", new Span("i18n/en.json", 3, 3))
                .build(),
            Set.of(),
            Set.of(NodeKind.COPY_KEY),
            Map.of(),
            Map.of());

    GateResult result = gate.run(tree);

    assertThat(gate.id()).isEqualTo("copy");
    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly("no route inventory was read, so no UI state was checked");
  }
}
