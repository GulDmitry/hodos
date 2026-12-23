package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FixturesTest {

  @TempDir private Path root;

  @Test
  void fixtureWhoseGraphEqualsItsExpectedGraphGivesNoDifferenceAndFiresItsRules()
      throws IOException {
    Files.createDirectories(root.resolve("fixtures/one-rule/rules"));
    Files.writeString(root.resolve("fixtures/one-rule/rules/login.md"), "# Login\n");
    Files.writeString(root.resolve("fixtures/README.md"), "# Fixtures of acme\n");
    Files.writeString(
        root.resolve("fixtures/one-rule/expected.graph.yml"),
        """
        nodes:
          - {id: 'rules/login.md#login', kind: rule, file: rules/login.md, lines: 1-1,
             fields: {path: Login, title: Login}}
        """);

    assertThat(
            new Fixtures(
                    new ProfileLoader()
                        .reader(
                            "acme/profile.yml",
                            "{profile: acme, version: 1, schema: hodos-profile/1,"
                                + " files: [{id: part, glob: 'rules/*.md'}],"
                                + " nodes: [{kind: rule, in: part, select: heading}]}"))
                .run(root))
        .isEqualTo(new FixtureRun(List.of(), new TreeSet<>()));
  }

  @Test
  void entriesTheProfileNoLongerBuildsAreMissingAndOneNotExpectedIsExtra() throws IOException {
    Files.createDirectories(root.resolve("fixtures/drift"));
    Files.writeString(root.resolve("fixtures/drift/login.md"), "# Sign in\n");
    Files.writeString(
        root.resolve("fixtures/drift/expected.graph.yml"),
        """
        nodes:
          - {id: 'login.md#login', kind: rule, file: login.md, lines: 1-1, fields: {title: Login}}
        edges:
          - {from: 'login.md#login', kind: mentions, to: 'login.md#r9', file: login.md, line: 1,
             resolved: false}
        diagnostics:
          - {code: dangling-reference, subject: R9, file: login.md, line: 1}
        """);

    assertThat(
            new Fixtures(
                    new ProfileLoader()
                        .reader(
                            "acme/profile.yml",
                            "{profile: acme, version: 1, schema: hodos-profile/1,"
                                + " files: [{id: part, glob: '*.md'}],"
                                + " nodes: [{kind: rule, in: part, select: heading}]}"))
                .run(root)
                .differences())
        .containsExactly(
            "drift: missing node `login.md#login`",
            "drift: extra node `login.md#sign-in`",
            "drift: missing edge `login.md#login -mentions-> login.md#r9`",
            "drift: missing diagnostic `dangling-reference R9`");
  }

  @Test
  void ruleNoFixtureFiresIsNamedByItsPointer() throws IOException {
    Files.createDirectories(root.resolve("fixtures/empty"));
    Files.writeString(root.resolve("fixtures/empty/expected.graph.yml"), "");

    assertThat(
            new Fixtures(
                    new ProfileLoader()
                        .reader(
                            "acme/profile.yml",
                            "{profile: acme, version: 1, schema: hodos-profile/1,"
                                + " files: [{id: part, glob: '*.md'}],"
                                + " nodes: [{kind: rule, in: part, select: heading}]}"))
                .run(root)
                .unfired())
        .containsExactly("/nodes/0");
  }

  @Test
  void expectedGraphIsReadAsNoFileOfItsFixture() throws IOException {
    Files.createDirectories(root.resolve("fixtures/manifest-only"));
    Files.writeString(root.resolve("fixtures/manifest-only/expected.graph.yml"), "{}\n");

    assertThat(
            new Fixtures(
                    new ProfileLoader()
                        .reader(
                            "acme/profile.yml",
                            """
                            {profile: acme, version: 1, schema: hodos-profile/1,
                            files: [{id: manifest, glob: '*.yml'}, {id: part, glob: '*.md'}],
                            scopes: {corpus: {}}, namespaces: {requirement: {declared-in: corpus,
                            reach: corpus, prefixes-from: {file: manifest, path: /prefixes}}},
                            nodes: [{kind: requirement, in: part, select: table-row,
                            id: {column: 1}, namespace: requirement}]}
                            """))
                .run(root)
                .differences())
        .isEmpty();
  }

  @Test
  void nodeAndEdgeWhoseFieldsChangedAreEachNamedChangedOnce() throws IOException {
    Files.createDirectories(root.resolve("fixtures/retitled"));
    Files.writeString(
        root.resolve("fixtures/retitled/rules.md"),
        "| Id | Rule |\n|----|------|\n| R1 | Paid after R2 |\n| R2 | Paid once |\n");
    Files.writeString(
        root.resolve("fixtures/retitled/expected.graph.yml"),
        """
        nodes:
          - {id: '#requirement:R1', kind: requirement, file: rules.md, lines: 3-3,
             fields: {Id: R1, Rule: Paid after R2}}
          - {id: '#requirement:R2', kind: requirement, file: rules.md, lines: 4-4,
             fields: {Id: R2, Rule: Paid twice}}
        edges:
          - {from: '#requirement:R1', kind: mentions, to: '#requirement:R2',
             file: rules.md, line: 9}
        """);

    assertThat(
            new Fixtures(
                    new ProfileLoader()
                        .reader(
                            "acme/profile.yml",
                            "{profile: acme, version: 1, schema: hodos-profile/1,"
                                + " files: [{id: part, glob: '*.md'}], scopes: {corpus: {}},"
                                + " namespaces: {requirement: {declared-in: corpus,"
                                + " reach: corpus}},"
                                + " nodes: [{kind: requirement, in: part, select: table-row,"
                                + " id: {column: 1}, namespace: requirement}],"
                                + " mentions: [{pattern: '(?P<id>R\\d+)', namespace: requirement,"
                                + " edge: mentions}]}"))
                .run(root)
                .differences())
        .containsExactly(
            "retitled: changed node `#requirement:R2`",
            "retitled: changed edge `#requirement:R1 -mentions-> #requirement:R2`");
  }
}
