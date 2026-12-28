package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SpecTree;
import org.junit.jupiter.api.Test;

class OrphanTest {

  @Test
  void pageLinkingOnlyToItselfIsNeverOrphaned() {
    SpecTree clean =
        new TestTreeBuilder().linking("help.md", "[Help](help.md)\n", "help.md").tree();

    MutatedTree injected =
        Injectors.named("orphan").inject(clean, new Sample(1, 1), new FakeMutator());

    assertThat(injected.text("help.md")).hasValue("[Help](help.md)\n");
  }
}
