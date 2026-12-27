package dev.hodos.core.layer;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FieldFactTest {

  @Test
  void columnOfHeldTableIsNamedInItsLayerWhateverItsCase() {
    assertThat(FieldFact.named("schema", Set.of("orders"), "Orders.Note"))
        .contains(new CanonicalId("#field:schema:orders.note"));
    assertThat(FieldFact.named("schema", Set.of("orders"), "hodos.yml")).isEmpty();
    assertThat(FieldFact.named("schema", Set.of("orders"), "orders.note()")).isEmpty();
  }

  @Test
  void fieldIdGivesItsLayerAndAnyOtherIdNone() {
    assertThat(FieldFact.layer(new CanonicalId("#field:entity:orders.note"))).contains("entity");
    assertThat(FieldFact.layer(new CanonicalId("#field:orders"))).isEmpty();
    assertThat(FieldFact.layer(new CanonicalId("#operation:GET /orders"))).isEmpty();
    assertThat(FieldFact.layer(new CanonicalId("orders"))).isEmpty();
  }

  @Test
  void fieldWithoutKnownTypeCarriesItsNullabilityAlone() {
    assertThat(
            new FieldFact(
                    "schema", "Orders", "Tags", Optional.empty(), true, new Span("a.sql", 1, 1))
                .node()
                .fields())
        .isEqualTo(Map.of("nullable", "true"));
  }

  @Test
  void columnOfSchemaQualifiedTableIsNamedByItsUnqualifiedTableWhenOnlyOneTableMatches() {
    assertThat(FieldFact.named("schema", Set.of("shop.orders", "shop.items"), "Orders.Note"))
        .contains(new CanonicalId("#field:schema:shop.orders.note"));
    assertThat(FieldFact.named("schema", Set.of("shop.orders", "billing.orders"), "orders.note"))
        .isEmpty();
  }

  @Test
  void fieldKnownTypeAndAllowedValuesAreCarriedOnItsNodeAndReadBack() {
    Node node =
        new FieldFact(
                "schema",
                "orders",
                "state",
                Optional.of(TypeFamily.TEXT),
                false,
                new Span("a.sql", 1, 1))
            .holding(List.of("OPEN", "PAID"))
            .node();

    assertThat(node.fields())
        .containsEntry(FieldFact.TYPE, TypeFamily.TEXT.label())
        .containsEntry(FieldFact.VALUES, "OPEN\nPAID");
    assertThat(FieldFact.valuesOf(node)).containsExactly("OPEN", "PAID");
    assertThat(
            FieldFact.valuesOf(
                new FieldFact("schema", "o", "c", Optional.empty(), true, new Span("a.sql", 1, 1))
                    .node()))
        .isEmpty();
  }
}
