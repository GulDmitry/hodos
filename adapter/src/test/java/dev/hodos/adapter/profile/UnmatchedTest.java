package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class UnmatchedTest {

  @Test
  void tableWhoseHeaderNoRuleClaimsGivesOneUnmatchedStructureNamingFileAndLine() {
    Reading reading =
        new ProfileLoader()
            .reader(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}, {id: other, glob: 'other/*.md'}],
                ignore: [{table: '^Owner \\| Team$', in: other}, {table: '^Id \\| Owner$'}],
                nodes: [{kind: section, in: part, select: heading},
                {kind: requirement, in: part, select: table-row,
                id: {column: 1, pattern: '^R\\d+$'}}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/rules.md",
                        """
                        # Rules

                        | Id | Rule |
                        |----|------|
                        | R1 | paid once |

                        ## Owners

                        | Owner | Team |
                        |-------|------|
                        | me | ledger |
                        """)));

    assertThat(reading.facts().diagnostics())
        .containsExactly(
            new Diagnostic(
                "unmatched-structure",
                "Owner | Team",
                List.of(new Span("billing/rules.md", 9, 9))));
  }

  @Test
  void tableAnIgnoreRuleNamesGivesNothing() {
    Reading reading =
        new ProfileLoader()
            .reader(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}],
                ignore: [{table: '^Owner \\| Team$', in: part}, {heading: '^Owners$'}],
                nodes: [{kind: section, in: part, select: heading, levels: [1]},
                {kind: requirement, in: part, select: table-row,
                id: {column: 1, pattern: '^R\\d+$'}}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/rules.md",
                        """
                        # Rules

                        | Id | Rule |
                        |----|------|
                        | R1 | paid once |

                        ## Owners

                        | Owner | Team |
                        |-------|------|
                        | me | ledger |
                        """)));

    assertThat(reading.facts().diagnostics()).isEmpty();
  }

  @Test
  void headingNoRuleClaimsGivesOneUnmatchedStructureNamingItsText() {
    Reading reading =
        new ProfileLoader()
            .reader(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}],
                ignore: [{table: '^Owner'}],
                nodes: [{kind: section, in: part, select: heading, levels: [1]},
                {kind: requirement, in: part, select: table-row,
                id: {column: 1, pattern: '^R\\d+$'}}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/rules.md",
                        """
                        # Rules

                        | Id | Rule |
                        |----|------|
                        | R1 | paid once |

                        ## Owners

                        | Owner | Team |
                        |-------|------|
                        | me | ledger |
                        """)));

    assertThat(reading.facts().diagnostics())
        .containsExactly(
            new Diagnostic(
                "unmatched-structure", "Owners", List.of(new Span("billing/rules.md", 7, 7))));
  }

  @Test
  void headingAndTableInsideListItemNoRuleClaimsGiveOneUnmatchedStructureEach() {
    Reading reading =
        new ProfileLoader()
            .reader(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '*/*.md'}],
                nodes: [{kind: section, in: part, select: heading, levels: [1]}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/rules.md",
                        """
                        # Rules

                        - ## Owners

                          | Owner | Team |
                          |-------|------|
                          | me | ledger |
                        """)));

    assertThat(reading.facts().diagnostics())
        .containsExactly(
            new Diagnostic(
                "unmatched-structure", "Owners", List.of(new Span("billing/rules.md", 3, 3))),
            new Diagnostic(
                "unmatched-structure",
                "Owner | Team",
                List.of(new Span("billing/rules.md", 5, 5))));
  }
}
