package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SpecTree;
import org.junit.jupiter.api.Test;

class RetitledTest {

  @Test
  void duplicateTitleAtFullRateKeepsOneRequirementAsTheDonor() {
    SpecTree clean = new TestTreeBuilder().tree();

    MutatedTree injected =
        Injectors.named("duplicate-title").inject(clean, new Sample(1, 1), new FakeMutator());

    assertThat(injected.injected()).isEqualTo(1);
  }

  @Test
  void edgeToRetitledTermFollowsItsNewId() {
    SpecTree clean = new TestTreeBuilder().unwritten(1, "#term:Session").tree();

    MutatedTree injected =
        Injectors.named("two-meaning-term").inject(clean, new Sample(0.5, 1), new FakeMutator());

    assertThat(injected.graph().edges())
        .filteredOn(edge -> "#term:Session".equals(edge.reference()))
        .extracting(edge -> edge.to().value())
        .containsExactly("#term:Token");
  }
}
