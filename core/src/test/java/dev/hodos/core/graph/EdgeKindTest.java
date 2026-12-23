package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import org.junit.jupiter.api.Test;

class EdgeKindTest {

  @Test
  void anEdgeKindNobodyDeclaredFailsTheBuildNamingTheKindAndTheFragmentsSource() {
    UnknownKindException refused =
        catchThrowableOfType(
            UnknownKindException.class, () -> EdgeKind.named("blocks", "specs/orders.md"));

    assertThat(refused.kind()).isEqualTo("blocks");
    assertThat(refused.source()).isEqualTo("specs/orders.md");
  }

  @Test
  void aListedEdgeKindIsReadByItsSpecName() {
    assertThat(EdgeKind.named("depends-on", "specs/orders.md")).isEqualTo(EdgeKind.DEPENDS_ON);
  }
}
