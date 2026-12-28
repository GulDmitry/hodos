package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class CanonicalIdTest {

  @Test
  void anIdGivesTheScopeBeforeItsFirstHashAndTheWholeIdWithout() {
    CanonicalId anchored = new CanonicalId("docs/rules/style.md#comments");
    CanonicalId whole = new CanonicalId("LICENSE");

    assertThat(anchored.scope()).isEqualTo("docs/rules/style.md");
    assertThat(anchored.local()).contains("comments");
    assertThat(whole.scope()).isEqualTo("LICENSE");
    assertThat(whole.local()).isEqualTo(Optional.empty());
  }

  @Test
  void anIdOpeningWithHashHasAnEmptyScopeAndAllAfterTheHashAsLocal() {
    CanonicalId id = CanonicalId.declared("", "top");

    assertThat(id.scope()).isEmpty();
    assertThat(id.local()).contains("top");
  }
}
