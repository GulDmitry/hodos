package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SpecTree;
import org.junit.jupiter.api.Test;

class OversizedTest {

  @Test
  void oversizedNodeWritesNoFillerInsideFence() {
    SpecTree clean = new TestTreeBuilder().fenced("specs/a.md", 5, 6).tree();

    MutatedTree injected =
        Injectors.named("oversized-node").inject(clean, new Sample(1, 1), new FakeMutator());

    assertThat(injected.text("specs/a.md").orElseThrow().lines().toList())
        .contains(
            "- **WHEN** the password holds",
            "A user SHALL sign in." + " This sentence adds words and no meaning.".repeat(16));
  }
}
