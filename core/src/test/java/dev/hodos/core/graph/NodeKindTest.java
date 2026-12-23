package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import org.junit.jupiter.api.Test;

class NodeKindTest {

  @Test
  void aNodeKindNobodyDeclaredFailsTheBuildNamingTheKindAndTheFragmentsSource() {
    UnknownKindException refused =
        catchThrowableOfType(
            UnknownKindException.class, () -> NodeKind.named("question", "specs/orders.md"));

    assertThat(refused.kind()).isEqualTo("question");
    assertThat(refused.source()).isEqualTo("specs/orders.md");
  }

  @Test
  void aListedNodeKindIsReadByItsSpecName() {
    assertThat(NodeKind.named("ui-state", "screens/cart.md")).isEqualTo(NodeKind.UI_STATE);
  }
}
