package dev.hodos.adapter.i18n;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class RouteInventoryTest {

  @Test
  void declaredStateGivesOneUiStateNodeWithItsRouteItsCopyKeyAndItsSpan() {
    RouteInventory inventory =
        new RouteInventory(
            new TreeMap<>(
                Map.of(
                    "ui/routes.yaml",
                    """
                    /checkout:
                      payment-failed: checkout.failed
                      paid: checkout.paid
                    /orders: {}
                    """)));

    Graph facts = inventory.facts();

    assertThat(facts.nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#ui-state:paid"),
                NodeKind.UI_STATE,
                "ui",
                new Span("ui/routes.yaml", 3, 3),
                new TreeMap<>(Map.of("route", "/checkout", Node.KEY, "checkout.paid"))),
            new Node(
                new CanonicalId("#ui-state:payment-failed"),
                NodeKind.UI_STATE,
                "ui",
                new Span("ui/routes.yaml", 2, 2),
                new TreeMap<>(Map.of("route", "/checkout", Node.KEY, "checkout.failed"))));
    assertThat(facts.diagnostics()).isEmpty();
    assertThat(inventory.kinds()).containsExactly(NodeKind.UI_STATE);
  }

  @Test
  void stateNameNamesTheStateOnlyWhenTheInventoryHoldsIt() {
    RouteInventory inventory =
        new RouteInventory(
            new TreeMap<>(Map.of("ui/routes.yaml", "/checkout:\n  paid: checkout.paid\n")));

    assertThat(inventory.named("paid")).contains(new CanonicalId("#ui-state:paid"));
    assertThat(inventory.named("refunded")).isEqualTo(Optional.empty());
  }

  @Test
  void stateNamingNoCopyKeyGivesParseDiagnosticNamingTheFile() {
    RouteInventory inventory =
        new RouteInventory(
            new TreeMap<>(Map.of("ui/routes.yaml", "/checkout:\n  paid: {text: checkout.paid}\n")));

    assertThat(inventory.facts().diagnostics())
        .extracting(Diagnostic::code, Diagnostic::subject, Diagnostic::spans)
        .containsExactly(
            tuple(
                "parse-error",
                "state `paid` of route `/checkout` names no copy key",
                java.util.List.of(new Span("ui/routes.yaml", 2, 2))));
  }

  @Test
  void routeFileRepeatingOneKeyGivesParseDiagnosticNamingTheKey() {
    RouteInventory inventory =
        new RouteInventory(
            new TreeMap<>(Map.of("ui/routes.yaml", "/checkout: {}\n/checkout: {}\n")));

    assertThat(inventory.facts().diagnostics())
        .singleElement()
        .satisfies(diagnostic -> {
          assertThat(diagnostic.code()).isEqualTo("parse-error");
          assertThat(diagnostic.subject()).contains("Duplicate").contains("/checkout");
        });
  }
}
