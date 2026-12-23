package dev.hodos.adapter.profile.load;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;

import dev.hodos.adapter.yaml.StrictYaml;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProfileSchemaTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          {profile: acme, version: 1} | schema
          {version: 1, schema: hodos-profile/1} | profile
          {profile: acme, version: 1, schema: hodos-profile/1, nodes: [{in: part, select: heading}]} | kind
          """)
  void aRequiredKeyLeftOutFailsNamingIt(String profile, String key) {
    assertThat(new ProfileSchema().problems(new StrictYaml().read(profile)))
        .singleElement(STRING)
        .contains("required", key);
  }

  @Test
  void aSchemaHodosDoesNotHaveFailsNamingItAndTheSchemasItHas() {
    assertThat(
            new ProfileSchema()
                .problems(
                    new StrictYaml().read("{profile: acme, version: 1, schema: hodos-profile/9}")))
        .singleElement(STRING)
        .contains("/schema", "hodos-profile/9", "hodos-profile/1");
  }

  @Test
  void aSelectOutsideTheClosedSelectsFailsNamingIt() {
    assertThat(
            new ProfileSchema()
                .problems(
                    new StrictYaml()
                        .read(
                            "{profile: acme, version: 1, schema: hodos-profile/1,"
                                + " nodes: [{kind: section, in: part, select: paragraph}]}")))
        .singleElement(STRING)
        .contains("/nodes/0/select", "paragraph", "table-row");
  }

  @Test
  void everyKeyOutsideTheSchemaIsNamedInOneFailure() {
    assertThat(
            new ProfileSchema()
                .problems(
                    new StrictYaml()
                        .read(
                            "{profile: acme, version: 1, schema: hodos-profile/1, snodes: [],"
                                + " mentions: [{pattern: x, namespace: by-prefix, edge: mentions,"
                                + " rnage: expand}]}")))
        .satisfiesExactly(
            problem -> assertThat(problem).contains("snodes"),
            problem -> assertThat(problem).contains("/mentions/0", "rnage"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"if", "let", "for-each"})
  void aConditionalOrVariableIsKeyOutsideTheSchema(String key) {
    assertThat(
            new ProfileSchema()
                .problems(
                    new StrictYaml()
                        .read(
                            "{profile: acme, version: 1, schema: hodos-profile/1, "
                                + key
                                + ": draft}")))
        .singleElement(STRING)
        .contains(key);
  }

  @Test
  void aNamespaceNamedByPrefixFailsAsTheNameIsReserved() {
    assertThat(
            new ProfileSchema()
                .problems(
                    new StrictYaml()
                        .read(
                            "{profile: acme, version: 1, schema: hodos-profile/1,"
                                + " namespaces: {by-prefix: {declared-in: folder,"
                                + " reach: folder}}}")))
        .singleElement(STRING)
        .contains("/namespaces", "by-prefix");
  }
}
