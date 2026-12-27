package dev.hodos.adapter.profile.lint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;

import dev.hodos.adapter.yaml.StrictYaml;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProfileLintTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          {files: [{id: part, glob: '*.md', header: '(a)\\1'}]} | /files/0/header
          {files: [{id: part, glob: '*.md'}], nodes: [{kind: section, in: part, select: heading, pattern: '(a)\\1'}]} | /nodes/0/pattern
          {files: [{id: part, glob: '*.md'}], nodes: [{kind: requirement, in: part, select: table-row, id: {column: 1, pattern: '(a)\\1'}}]} | /nodes/0/id/pattern
          {files: [{id: part, glob: '*.md'}], nodes: [{kind: decision, in: part, select: field-table, id: {heading-pattern: '(a)\\1'}}]} | /nodes/0/id/heading-pattern
          {ignore: [{heading: '(a)\\1'}]} | /ignore/0/heading
          {ignore: [{table: '(a)\\1'}]} | /ignore/0/table
          """)
  void aPatternOfEveryPlaceIsCompiled(String profile, String place) {
    assertThat(new ProfileLint().problems(new StrictYaml().read(profile)))
        .singleElement(STRING)
        .contains("`(a)\\1`", place, "invalid escape sequence");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{files: [{id: part, glob: '*.md',"
            + " header: '^<!--(?P<role>part)\\|(?P<attrs>[^>]*)-->'}]}",
        "{files: [{id: part, glob: '*.md'}],"
            + " nodes: [{kind: section, in: part, select: heading,"
            + " pattern: '^(?P<id>\\d+) (?P<title>.+)$'}]}",
        "{mentions: [{pattern: '(?P<prefix>R|D)(?P<n>\\d+)', namespace: by-prefix,"
            + " edge: mentions}]}",
        "{files: [{id: m, glob: '*/m.yml'}], scopes: {corpus: {}, folder: {parent: corpus,"
            + " from: directory}}, namespaces: {requirement: {declared-in: folder, reach: corpus,"
            + " prefixes-from: {file: m, path: /p}}}, mentions: [{pattern:"
            + " '(?P<prefix>R)(?P<n>\\d+)', namespace: by-prefix, edge: mentions}]}"
      })
  void aProfileWhosePatternsHoldOnlyGroupsTheirPlaceReadsLoads(String profile) {
    assertThat(new ProfileLint().problems(new StrictYaml().read(profile))).isEmpty();
  }

  @Test
  void aKeyHoldingSlashIsNamedByItsEscapedPointer() {
    assertThat(
            new ProfileLint()
                .problems(
                    new StrictYaml()
                        .read(
                            "{files: [{id: part, glob: '*.md'}],"
                                + " nodes: [{kind: decision, in: part, select: field-table,"
                                + " fields: {'In/Out': {edge: replaces}}}]}")))
        .singleElement(STRING)
        .contains("/nodes/0/fields/In~1Out/edge");
  }

  @Test
  void aNodePatternGroupBeyondIdAndTitleFailsNamingIt() {
    assertThat(
            new ProfileLint()
                .problems(
                    new StrictYaml()
                        .read(
                            "{files: [{id: part, glob: '*.md'}],"
                                + " nodes: [{kind: section, in: part, select: heading,"
                                + " pattern: '^(?P<id>\\d+)\\s+(?P<rank>\\d)"
                                + "\\s+(?P<title>.+)$'}]}")))
        .singleElement(STRING)
        .contains("`rank`", "/nodes/0/pattern")
        .doesNotContain("`title`");
  }

  @Test
  void anIdPatternGroupFailsSayingItsPlaceReadsNoGroup() {
    assertThat(
            new ProfileLint()
                .problems(
                    new StrictYaml()
                        .read(
                            "{files: [{id: part, glob: '*.md'}],"
                                + " nodes: [{kind: requirement, in: part, select: table-row,"
                                + " id: {column: 1, pattern: '(?P<n>R\\d+)'}}]}")))
        .singleElement(STRING)
        .endsWith(
            "/nodes/0/id/pattern: group `n` of pattern `(?P<n>R\\d+)` is read by no rule;"
                + " this place reads no group");
  }

  @Test
  void aNamespaceWithoutPrefixesIsNotNamedByMentionByPrefix() {
    assertThat(
            new ProfileLint()
                .problems(
                    new StrictYaml()
                        .read(
                            "{files: [{id: m, glob: '*/m.yml'}], scopes: {corpus: {},"
                                + " folder: {parent: corpus, from: directory}},"
                                + " namespaces: {requirement: {declared-in: folder, reach: corpus,"
                                + " prefixes-from: {file: m, path: /p}}, decision: {declared-in:"
                                + " folder, reach: corpus}}, mentions: [{pattern:"
                                + " '(?P<prefix>R)(?P<n>\\d+)', namespace: by-prefix,"
                                + " edge: mentions}]}")))
        .singleElement(STRING)
        .contains("`decision`", "/namespaces/decision");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          "{files: [{id: part, glob: '*.md'}], scopes: {corpus: {}, folder: {parent: corpus, from: directory}}, namespaces: {requirement: {declared-in: folder, reach: corpus}}, nodes: [{kind: requirement, in: part, select: table-row, namespace: requirment}, {kind: requirement, in: part, select: table-row, namespace: requirement}]}" | /nodes/0/namespace
          "{scopes: {corpus: {}, folder: {parent: corpus, from: directory}}, namespaces: {requirement: {declared-in: folder, reach: corpus}}, nodes: [{kind: requirement, in: part, select: table-row, namespace: requirement}], files: [{id: part, glob: '*.md'}], mentions: [{pattern: '(?P<id>R\\d+)', namespace: requirment, edge: mentions}]}" | /mentions/0/namespace
          """)
  void aRuleNamingNamespaceNoneDeclaresFailsNamingIt(String profile, String place) {
    assertThat(new ProfileLint().problems(new StrictYaml().read(profile)))
        .singleElement(STRING)
        .contains("`requirment`", place, "requirement");
  }

  @Test
  void aDeclaredNamespaceNoRuleNamesFailsNamingIt() {
    assertThat(
            new ProfileLint()
                .problems(
                    new StrictYaml()
                        .read(
                            "{scopes: {corpus: {}, folder: {parent: corpus, from: directory}},"
                                + " namespaces: {section: {declared-in: folder, reach: folder}}}")))
        .singleElement(STRING)
        .contains("`section`", "/namespaces/section");
  }

  @Nested
  class Loading {

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        quoteCharacter = '"',
        textBlock =
            """
            {scopes: {corpus: {}, folder: {parent: corpus, from: directory}}, namespaces: {requirement: {declared-in: folder, reach: corpus}}, mentions: [{pattern: '\\bR\\d+\\b', namespace: requirement, edge: mentions}]} | `\\bR\\d+\\b` | `id`
            {mentions: [{pattern: '(?P<prefix>R)\\d+', namespace: by-prefix, edge: mentions}]} | `(?P<prefix>R)\\d+` | `n`
            """)
    void mentionPatternWithoutIdGroupFailsLoadingNamingThePattern(
        String profile, String pattern, String group) {
      assertThat(new ProfileLint().problems(new StrictYaml().read(profile)))
          .singleElement(STRING)
          .contains(pattern, group, "/mentions/0/pattern");
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        quoteCharacter = '"',
        textBlock =
            """
            {files: [{id: part, glob: '*.md'}], nodes: [{kind: section, in: parts, select: heading}]} | `parts` | /nodes/0/in
            {files: [{id: delta, glob: '*.md'}], scopes: {delta: {from: file(deltas)}}} | `deltas` | /scopes/delta/from
            {files: [{id: part, glob: '*.md'}], ignore: [{table: '^Owner$', in: parts}]} | `parts` | /ignore/0/in
            """)
    void nodeRuleNamingUndeclaredFileIdFailsLoadingNamingIt(
        String profile, String file, String place) {
      assertThat(new ProfileLint().problems(new StrictYaml().read(profile)))
          .singleElement(STRING)
          .contains(file, place);
    }

    @Test
    void codeMentionPatternWithoutIdGroupFailsLoadingNamingThePattern() {
      assertThat(
              new ProfileLint()
                  .problems(new StrictYaml().read("{code-mentions: [{pattern: '\\bR\\d+\\b'}]}")))
          .singleElement(STRING)
          .contains("`\\bR\\d+\\b`", "`id`", "/code-mentions/0/pattern");
    }
  }
}
