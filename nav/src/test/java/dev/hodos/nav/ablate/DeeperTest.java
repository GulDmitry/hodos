package dev.hodos.nav.ablate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SpecTree;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeeperTest {

  @ParameterizedTest
  @CsvSource({"guide.txt, via-1.txt", "NOTES, via-1"})
  void depthNamesTheNewPageInTheLinkingPagesFormat(String page, String via) {
    SpecTree clean =
        new TestTreeBuilder().linking(page, "[Terms](glossary.md)\n", "glossary.md").tree();

    MutatedTree injected =
        Injectors.named("depth").inject(clean, new Sample(1, 1), new FakeMutator());

    assertThat(injected.text(page)).hasValue("[Terms](" + via + ")\n");
  }

  @Test
  void depthNeverOverwritesPageTheTreeHolds() {
    SpecTree clean = new TestTreeBuilder().written("via-1.md", "# Kept\n").tree();

    MutatedTree injected =
        Injectors.named("depth").inject(clean, new Sample(0.5, 1), new FakeMutator());

    assertThat(injected.text("via-1.md")).hasValue("# Kept\n");
    assertThat(injected.text("via-2.md")).hasValue("# Terms\n\n[Terms](glossary.md)\n");
  }
}
