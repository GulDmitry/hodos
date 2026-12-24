package dev.hodos.adapter.profile.suggest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import dev.hodos.adapter.profile.Profiles;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class DraftTest {

  @Test
  void numberedHeadingsGiveOneSectionRulePerLevelWithItsCountAndAnUnnumberedOneNone() {
    String draft =
        new Draft()
            .text(
                Counts.of(
                    new TreeMap<>(
                        Map.of(
                            "refunds.md",
                            "## 1. Refunds\n\n### 1.1 Late\n\n## 2. Credits\n\n## Notes\n"))));

    assertThat(draft)
        .contains(
            "  - { kind: section, in: page, select: heading, levels: [2],"
                + " pattern: '^(?P<id>\\d+(?:\\.\\d+)*)\\.?\\s+(?P<title>.+)$' }  # 2\n",
            "  - { kind: section, in: page, select: heading, levels: [3],"
                + " pattern: '^(?P<id>\\d+(?:\\.\\d+)*)\\.?\\s+(?P<title>.+)$' }  # 1\n");
  }

  @Test
  void firstLineHeaderGivesItsFileRoleAheadOfThePageRoleAndItsRowsAreReadInIt() {
    String draft =
        new Draft()
            .text(
                Counts.of(
                    new TreeMap<>(
                        Map.of(
                            "refunds.md",
                            "<!-- part | owner: x -->\n| Id | Rule |\n|--|--|\n| D-4 | Paid |\n",
                            "notes.md",
                            "# Notes\n"))));

    assertThat(draft)
        .contains(
            """
            files:
              - { id: part, glob: '**/*.md', header: '^<!--\\s*part\\b' }  # 1
              - { id: page, glob: '**/*.md' }  # 1
            """,
            "  - { kind: requirement, in: part, select: table-row,"
                + " id: { column: ['Id', 1], pattern: '^D-\\d+$' } }  # 1\n");
  }

  @Test
  void treeWithoutRepeatedStructureDraftsAnEmptyNodeList() {
    String draft = new Draft().text(Counts.of(new TreeMap<>(Map.of("notes.md", "# Notes\n"))));

    assertThat(draft).contains("nodes: []\n");
  }

  @Test
  void tableWithAnEmptyFirstHeaderDraftsLoadableProfile() {
    String draft =
        new Draft()
            .text(
                Counts.of(
                    new TreeMap<>(Map.of("rules.md", "| | Rule |\n|--|--|\n| R1 | Paid |\n"))));

    assertThatCode(() -> new Profiles().loaded("draft/profile.yml", draft))
        .doesNotThrowAnyException();
  }
}
