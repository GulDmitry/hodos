package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

class ProfileTestCommandTest {

  @TempDir private Path root;

  @Test
  void fixtureWhoseGraphEqualsExpectedPrintsNothingAndExitsZero() throws IOException {
    Files.createDirectories(root.resolve("profiles/acme/fixtures/one-rule"));
    Files.writeString(
        root.resolve("profiles/acme/profile.yml"),
        "{profile: acme, version: 1, schema: hodos-profile/1, files: [{id: part, glob: '*.md'}],"
            + " nodes: [{kind: rule, in: part, select: heading}]}");
    Files.writeString(root.resolve("profiles/acme/fixtures/one-rule/login.md"), "# Login\n");
    Files.writeString(
        root.resolve("profiles/acme/fixtures/one-rule/expected.graph.yml"),
        "nodes: [{id: 'login.md#login', kind: rule, file: login.md, lines: 1-1,"
            + " fields: {path: Login, title: Login}}]\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("profile", "test", "acme", root.toString(), "--coverage");

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void nodeTheProfileNoLongerBuildsIsNamedMissingAndExitIsOne() throws IOException {
    Files.createDirectories(root.resolve("profiles/acme/fixtures/rows"));
    Files.writeString(
        root.resolve("profiles/acme/profile.yml"),
        "{profile: acme, version: 1, schema: hodos-profile/1, files: [{id: part, glob: '*.md'}],"
            + " nodes: [{kind: requirement, in: part, select: table-row,"
            + " id: {column: 1, pattern: '^R\\d+$'}}]}");
    Files.writeString(
        root.resolve("profiles/acme/fixtures/rows/rules.md"),
        "| Id | Rule |\n|----|------|\n| REQ-12 | A refund is paid once |\n");
    Files.writeString(
        root.resolve("profiles/acme/fixtures/rows/expected.graph.yml"),
        "nodes: [{id: 'rules.md#R12', kind: requirement, file: rules.md, lines: 3-3,"
            + " fields: {}}]\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("profile", "test", "acme", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "rows: missing node `rules.md#R12`",
            "rows: extra diagnostic `unmatched-structure Id | Rule`");
  }

  @Test
  void coverageListsRuleNoFixtureFires() throws IOException {
    Files.createDirectories(root.resolve("profiles/acme/fixtures/prose"));
    Files.writeString(
        root.resolve("profiles/acme/profile.yml"),
        "{profile: acme, version: 1, schema: hodos-profile/1, files: [{id: part, glob: '*.md'}],"
            + " scopes: {corpus: {}}, namespaces: {requirement: {declared-in: corpus,"
            + " reach: corpus}}, nodes: [{kind: requirement, in: part, select: table-row,"
            + " id: {column: 1}, namespace: requirement}],"
            + " mentions: [{pattern: '(?P<id>R\\d+)', namespace: requirement, edge: mentions},"
            + " {pattern: '(?P<id>R\\d+)[–-]R?(?P<to>\\d+)', namespace: requirement,"
            + " edge: mentions, range: expand}]}");
    Files.writeString(root.resolve("profiles/acme/fixtures/prose/notes.md"), "No ids here.\n");
    Files.writeString(root.resolve("profiles/acme/fixtures/prose/expected.graph.yml"), "{}\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("profile", "test", "acme", root.toString(), "--coverage");

    assertThat(exit).isZero();
    assertThat(out.toString().lines())
        .containsExactly(
            "rule `/mentions/0` is fired by no fixture",
            "rule `/mentions/1` is fired by no fixture",
            "rule `/nodes/0` is fired by no fixture");
  }

  @ParameterizedTest
  @CsvSource({
    "profiles/acme, profiles/acme/fixtures",
    "profiles/acme/fixtures/rows, profiles/acme/fixtures/rows/expected.graph.yml"
  })
  void profileLackingFixturesOrExpectedGraphExitsTwoNamingWhatIsMissing(
      String created, String missing) throws IOException {
    Files.createDirectories(root.resolve(created));
    Files.writeString(
        root.resolve("profiles/acme/profile.yml"),
        "{profile: acme, version: 1, schema: hodos-profile/1, files: [{id: part, glob: '*.md'}]}");
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("profile", "test", "acme", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains(root.resolve(missing).toString());
  }
}
