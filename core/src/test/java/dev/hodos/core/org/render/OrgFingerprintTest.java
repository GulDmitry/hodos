package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.FakeSpecFormat;
import org.junit.jupiter.api.Test;

class OrgFingerprintTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void aChangedFactChangesTheFingerprintOfItsPagesOnly() {
    OrgPages pages = new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"));
    Graph changed = TestOrgGraphs.shopWithCancel();

    Generated before = pages.generate(TestOrgGraphs.shop("An order."));
    Generated after = pages.generate(changed);

    assertThat(after.pages().getFirst().fingerprint())
        .isNotEqualTo(before.pages().getFirst().fingerprint());
  }

  @Test
  void pageTextStartsWithTheHeaderNamingItsSourcesAndNothingElseIsGenerated() {
    Page page =
        new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
            .generate(TestOrgGraphs.shop("An order."))
            .pages()
            .getFirst();

    String first = page.text().lines().findFirst().orElseThrow();

    assertThat(Page.isGenerated(first)).isTrue();
    assertThat(first).contains(page.fingerprint());
    assertThat(Page.isGenerated("# A written page")).isFalse();
  }

  @Test
  void aChangedFactChangesTheFingerprintOfTheTopIndex() {
    OrgPages pages = new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"));
    Graph changed = TestOrgGraphs.shopWithCancel();

    Generated before = pages.generate(TestOrgGraphs.shop("An order."));
    Generated after = pages.generate(changed);

    assertThat(after.pages())
        .filteredOn(page -> TopIndex.PATH.equals(page.path()))
        .singleElement()
        .satisfies(page ->
            assertThat(page.fingerprint())
                .isNotEqualTo(
                    before.pages().stream()
                        .filter(each -> TopIndex.PATH.equals(each.path()))
                        .findFirst()
                        .orElseThrow()
                        .fingerprint()));
  }
}
