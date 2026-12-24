package dev.hodos.adapter.profile.node;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UnmatchedTest {

  @Test
  void headingAtLevelTheIgnoreRuleNamesGivesNothing() {
    assertThat(
            new Unmatched(
                    new ProfileLoader()
                        .load(
                            "acme/profile.yml",
                            """
                            {profile: acme, version: 1, schema: hodos-profile/1,
                            files: [{id: part, glob: '*/*.md'}],
                            ignore: [{heading: '.*', levels: [2], except: '^ADDED Requirements$'}]}
                            """))
                .diagnostics(
                    new DocumentTreeBuilder().read("billing/rules.md", "\n\n## Why\n"),
                    "part",
                    List.of()))
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"### Why, Why", "## ADDED Requirements, ADDED Requirements"})
  void headingAtLevelTheRuleLeavesOrItsExceptionMatchesIsUnmatched(String heading, String subject) {
    assertThat(
            new Unmatched(
                    new ProfileLoader()
                        .load(
                            "acme/profile.yml",
                            """
                            {profile: acme, version: 1, schema: hodos-profile/1,
                            files: [{id: part, glob: '*/*.md'}],
                            ignore: [{heading: '.*', levels: [2], except: '^ADDED Requirements$'}]}
                            """))
                .diagnostics(
                    new DocumentTreeBuilder().read("billing/rules.md", "\n\n" + heading + "\n"),
                    "part",
                    List.of()))
        .containsExactly(
            new Diagnostic(
                "unmatched-structure", subject, List.of(new Span("billing/rules.md", 3, 3))));
  }
}
