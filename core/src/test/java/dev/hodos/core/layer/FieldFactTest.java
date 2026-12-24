package dev.hodos.core.layer;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Span;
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
}
