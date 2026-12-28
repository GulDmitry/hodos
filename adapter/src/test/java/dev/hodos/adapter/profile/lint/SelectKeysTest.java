package dev.hodos.adapter.profile.lint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;

import dev.hodos.adapter.yaml.StrictYaml;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SelectKeysTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          "{kind: decision, select: field-table, levels: [2]}"                  | /nodes/0/levels
          "{kind: requirement, select: table-row, pattern: '^R\\d+$'}"          | /nodes/0/pattern
          "{kind: section, select: heading, id: {column: 1}}"                   | /nodes/0/id
          "{kind: decision, select: field-table, id: {pattern: '^D\\d+$'}}"     | /nodes/0/id/pattern
          "{kind: decision, select: front-matter, under-heading: Decisions}"    | /nodes/0/under-heading
          "{kind: decision, select: front-matter, id: {column: [id, 1]}}"       | /nodes/0/id/column
          "{kind: test, select: list-item, fields: {owner: {column: 2}}}"       | /nodes/0/fields
          """)
  void ruleKeyItsSelectDoesNotReadFailsLoadingNamingTheKey(String rule, String place) {
    assertThat(new SelectKeys().problems(new StrictYaml().read(rule), "/nodes/0"))
        .singleElement(STRING)
        .startsWith(place + ": ");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          "{kind: section, in: part, select: heading, levels: [2], under-heading: A, pattern: x, namespace: s}"
          "{kind: requirement, select: table-row, under-heading: A, id: {column: [Id, 1], pattern: x}, fields: {}}"
          "{kind: decision, select: field-table, id: {heading-pattern: x}, fields: {}}"
          "{kind: decision, select: front-matter, id: {column: id, pattern: x}, fields: {}}"
          "{kind: rule, select: fenced-block, under-heading: A, pattern: x}"
          """)
  void ruleHoldingOnlyKeysItsSelectReadsGivesNothing(String rule) {
    assertThat(new SelectKeys().problems(new StrictYaml().read(rule), "/nodes/0")).isEmpty();
  }
}
