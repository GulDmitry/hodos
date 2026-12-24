package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class ReadingTest {

  @Test
  void pathAnIgnoreRuleMatchesGivesNoNodeAndNoMentionWhileItsSiblingDoes() {
    Reading reading =
        new Profiles()
            .loaded(
                "acme/profile.yml",
                """
                {profile: acme, version: 1, schema: hodos-profile/1,
                files: [{id: part, glob: '**/*.md'}],
                ignore: [{glob: '**/archive/**'}],
                scopes: {corpus: {}},
                namespaces: {requirement: {declared-in: corpus, reach: corpus}},
                nodes: [{kind: requirement, in: part, select: table-row,
                id: {column: 1, pattern: '^R\\d+$'}, namespace: requirement}],
                mentions: [{pattern: '\\b(?P<id>R\\d+)\\b', namespace: requirement,
                edge: mentions}]}
                """)
            .read(
                new TreeMap<>(
                    Map.of(
                        "billing/archive/old.md",
                        """
                        | Id | Rule |
                        |----|------|
                        | R3 | paid twice |

                        See R1.
                        """,
                        "billing/rules.md",
                        """
                        | Id | Rule |
                        |----|------|
                        | R1 | paid once |

                        See R1.
                        """)));

    assertThat(reading.facts().nodes())
        .extracting(node -> node.span().file())
        .doesNotContain("billing/archive/old.md")
        .contains("billing/rules.md");
    assertThat(reading.facts().edges())
        .extracting(edge -> edge.span().file())
        .doesNotContain("billing/archive/old.md")
        .contains("billing/rules.md");
  }
}
