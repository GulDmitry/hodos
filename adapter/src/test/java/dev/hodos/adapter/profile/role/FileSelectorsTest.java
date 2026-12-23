package dev.hodos.adapter.profile.role;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.core.profile.FileSelector;
import dev.hodos.core.profile.IgnoreRule;
import dev.hodos.core.profile.Profile;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FileSelectorsTest {

  @Test
  void fileMatchingGlobAndHeaderGetsTheRoleAndTheHeaderGroups() {
    Profile profile =
        new Profile(
            "acme",
            List.of(
                new FileSelector(
                    "part",
                    "*/*.md",
                    Optional.of("^<!--\\s*(?P<kind>part)\\s*\\|\\s*owner=(?P<owner>\\w+)"))),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of());

    assertThat(
            new FileSelectors(profile)
                .role(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/02-orders.md", "<!-- part | owner=billing -->\n\n# Orders\n")))
        .contains(new FileRole("part", Map.of("kind", "part", "owner", "billing")));
  }

  @ParameterizedTest
  @ValueSource(strings = {"<!-- index -->\n\n# Orders\n", "# Orders\n"})
  void fileMatchingGlobWithOtherHeaderGetsNoRole(String text) {
    Profile profile =
        new Profile(
            "acme",
            List.of(new FileSelector("part", "*/*.md", Optional.of("^<!--\\s*part"))),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of());

    assertThat(
            new FileSelectors(profile)
                .role(new DocumentTreeBuilder().read("billing/02-orders.md", text)))
        .isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"billing/archive/old.md", "archive/old.md"})
  void pathAnIgnoreRuleMatchesGivesNoNodeAndNoMention(String path) {
    Profile profile =
        new Profile(
            "acme",
            List.of(new FileSelector("part", "**.md", Optional.empty())),
            List.of(
                new IgnoreRule(
                    Optional.of("**/archive/**"),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty())),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of());

    assertThat(
            new FileSelectors(profile)
                .role(new DocumentTreeBuilder().read(path, "| Id |\n|----|\n| R3 |\n")))
        .isEmpty();
  }

  @Test
  void fileMatchingTwoSelectorsGetsTheRoleOfTheFirst() {
    Profile profile =
        new Profile(
            "acme",
            List.of(
                new FileSelector("delta", "*/deltas/*.md", Optional.empty()),
                new FileSelector("page", "**.md", Optional.empty())),
            List.of(
                new IgnoreRule(
                    Optional.of("**/archive/**"),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty()),
                new IgnoreRule(
                    Optional.empty(),
                    Optional.of("fenced"),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty())),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of());

    assertThat(
            new FileSelectors(profile)
                .role(new DocumentTreeBuilder().read("billing/deltas/d1.md", "# D1\n")))
        .contains(new FileRole("delta", Map.of()));
  }
}
