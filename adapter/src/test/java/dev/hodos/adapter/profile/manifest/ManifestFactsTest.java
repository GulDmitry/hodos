package dev.hodos.adapter.profile.manifest;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ManifestFactsTest {

  @Test
  void prefixTwoFoldersGiveTwoNamespacesNamesInEachFolderItsOwnAndElsewhereTheOtherFoldersOnes() {
    ManifestFacts facts =
        new ManifestFacts(
            List.of(
                new Prefix(
                    "requirement",
                    "billing/",
                    "R",
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty()),
                new Prefix(
                    "decision",
                    "billing/",
                    "D",
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty()),
                new Prefix(
                    "requirement",
                    "shipping/",
                    "D",
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty())),
            Map.of());

    assertThat(facts.namespaces("billing/03-decisions.md"))
        .isEqualTo(Map.of("D", "decision", "R", "requirement"));
    assertThat(facts.namespaces("shipping/01-overview.md"))
        .isEqualTo(Map.of("D", "requirement", "R", "requirement"));
  }
}
