package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.FakeSpecFormat;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class FingerprintTest {

  @Test
  void sourcesInAnyOrderGiveOneSixteenCharacterFingerprint() {
    String forward = Fingerprint.of(Stream.of("a", "b"));

    assertThat(forward).hasSize(16).isEqualTo(Fingerprint.of(Stream.of("b", "a")));
  }

  @Test
  void sourcesOfAnotherTextGiveAnotherFingerprint() {
    assertThat(Fingerprint.of(Stream.of("a"))).isNotEqualTo(Fingerprint.of(Stream.of("b")));
  }

  @Test
  void twoSourcesGiveAnotherFingerprintThanTheirJoinedText() {
    assertThat(Fingerprint.of(Stream.of("a", "b"))).isNotEqualTo(Fingerprint.of(Stream.of("ab")));
  }

  @Test
  void capabilitiesDifferingInOneFactIdGiveAnotherFingerprint() {
    Fact first = new Fact("#entity:Order", NodeKind.ENTITY, "Order", "a/Order.src", "", "Order");
    Fact second = new Fact("#entity:Cart", NodeKind.ENTITY, "Order", "a/Order.src", "", "Order");

    assertThat(Fingerprint.of(new Capability("order", List.of(first), List.of())))
        .isNotEqualTo(Fingerprint.of(new Capability("order", List.of(second), List.of())));
  }

  @Test
  void capabilitiesDifferingInOneLinkGiveAnotherFingerprint() {
    Capability first =
        new Capability(
            "order", List.of(), List.of(new Capability.Link("#entity:A", "business/x", "order")));
    Capability second =
        new Capability(
            "order", List.of(), List.of(new Capability.Link("#entity:B", "business/x", "order")));

    assertThat(Fingerprint.of(first)).isNotEqualTo(Fingerprint.of(second));
  }

  @Test
  void capabilitiesDifferingInOneDependencyGiveAnotherFingerprint() {
    Capability first = new Capability("order", List.of(), List.of(), List.of("shop/api"));
    Capability second = new Capability("order", List.of(), List.of(), List.of("shop/web"));

    assertThat(Fingerprint.of(first)).isNotEqualTo(Fingerprint.of(second));
  }

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  @Test
  void aChangedFactChangesTheFingerprintOfItsPagesOnly() {
    OrgPages pages = new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"));
    Graph changed = new TestOrgShopsBuilder().shopWithCancel();

    Generated before = pages.generate(new TestOrgShopsBuilder().shop("An order."));
    Generated after = pages.generate(changed);

    assertThat(after.pages().getFirst().fingerprint())
        .isNotEqualTo(before.pages().getFirst().fingerprint());
  }

  @Test
  void pageTextStartsWithTheHeaderNamingItsSourcesAndNothingElseIsGenerated() {
    Page page =
        new OrgPages(limits.roomy(), new FakeSpecFormat("### Requirement:"))
            .generate(new TestOrgShopsBuilder().shop("An order."))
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
    Graph changed = new TestOrgShopsBuilder().shopWithCancel();

    Generated before = pages.generate(new TestOrgShopsBuilder().shop("An order."));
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
