package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CopyGateTest {

  private final CopyGate gate = new CopyGate(List.of("en", "de"));

  @Test
  void stateWithKeyOnlyInEnIsReportedNamingTheStateAndDe() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node("checkout#requirement:a-failed-payment-is-shown", NodeKind.REQUIREMENT)
                .node(
                    new CanonicalId("#ui-state:payment-failed"),
                    NodeKind.UI_STATE,
                    new Span("ui/routes.yaml", 3, 3),
                    Map.of("route", "/checkout", Node.KEY, "checkout.failed"))
                .node(
                    new CanonicalId("#copy-key:en/checkout.failed"),
                    NodeKind.COPY_KEY,
                    new Span("i18n/en.json", 3, 3),
                    Map.of(Node.LOCALE, "en", Node.KEY, "checkout.failed"))
                .node(
                    new CanonicalId("#copy-key:de/checkout.paid"),
                    NodeKind.COPY_KEY,
                    new Span("i18n/de.json", 3, 3),
                    Map.of(Node.LOCALE, "de", Node.KEY, "checkout.paid"))
                .edge(
                    new Edge(
                        new CanonicalId("checkout#requirement:a-failed-payment-is-shown"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#ui-state:payment-failed"),
                        new Span("specs/checkout/spec.md", 9, 9),
                        "payment-failed",
                        "payment-failed"))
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

  @Test
  void stateWithKeyInEveryConfiguredLocaleReportsNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node("checkout#requirement:a-failed-payment-is-shown", NodeKind.REQUIREMENT)
                .node(
                    new CanonicalId("#ui-state:payment-failed"),
                    NodeKind.UI_STATE,
                    new Span("ui/routes.yaml", 3, 3),
                    Map.of("route", "/checkout", Node.KEY, "checkout.failed"))
                .node(
                    new CanonicalId("#copy-key:en/checkout.failed"),
                    NodeKind.COPY_KEY,
                    new Span("i18n/en.json", 3, 3),
                    Map.of(Node.LOCALE, "en", Node.KEY, "checkout.failed"))
                .node(
                    new CanonicalId("#copy-key:de/checkout.failed"),
                    NodeKind.COPY_KEY,
                    new Span("i18n/de.json", 3, 3),
                    Map.of(Node.LOCALE, "de", Node.KEY, "checkout.failed"))
                .edge(
                    new Edge(
                        new CanonicalId("checkout#requirement:a-failed-payment-is-shown"),
                        EdgeKind.SPECIFIES,
                        new CanonicalId("#ui-state:payment-failed"),
                        new Span("specs/checkout/spec.md", 9, 9),
                        "payment-failed",
                        "payment-failed"))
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
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#ui-state:payment-failed"),
                    NodeKind.UI_STATE,
                    new Span("ui/routes.yaml", 3, 3),
                    Map.of("route", "/checkout", Node.KEY, "checkout.failed"))
                .node(
                    new CanonicalId("#copy-key:en/checkout.unused"),
                    NodeKind.COPY_KEY,
                    new Span("i18n/en.json", 4, 4),
                    Map.of(Node.LOCALE, "en", Node.KEY, "checkout.unused"))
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
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#copy-key:en/checkout.failed"),
                    NodeKind.COPY_KEY,
                    new Span("i18n/en.json", 3, 3),
                    Map.of(Node.LOCALE, "en", Node.KEY, "checkout.failed"))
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
