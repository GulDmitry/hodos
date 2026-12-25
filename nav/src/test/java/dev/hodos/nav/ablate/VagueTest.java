package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SpecTree;
import org.junit.jupiter.api.Test;

class VagueTest {

  @Test
  void theInjectedRequirementHoldsTheVagueWordTheSmellsGateReports() {
    SpecTree clean = new TestTreeBuilder().fenced("specs/a.md", 5, 6).tree();

    MutatedTree injected =
        Injectors.named("vague-word").inject(clean, new Sample(1, 1), new FakeMutator());

    assertThat(injected.text("specs/a.md").orElseThrow().lines().toList())
        .contains("A user SHALL quickly sign in.");
  }
}
