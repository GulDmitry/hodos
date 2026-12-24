package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.profile.load.ProfileLoader;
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

  @Test
  void customFixturesGraphEqualsItsExpectedGraphAndNoRuleIsUnfired() {
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .execute(
                "profile",
                "test",
                "custom",
                Path.of(System.getProperty("hodos.root")).resolve("examples").toString(),
                "--coverage");

    assertThat(out.toString()).isEmpty();
    assertThat(exit).isZero();
  }

  @Test
  void eachSeededDefectGivesExactlyItsFindingAndNoUnmatchedStructure() throws IOException {
    Path tree = new TestTreeBuilder(root).profiled("examples/profiles/custom", "shop");
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute("check", tree.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "billing/01-overview.md:13: reference `T1` resolves to no node [references]",
            "billing/04-notes.md:8: id `R7 is owned by billing/02-rules.md` is declared outside the"
                + " file owning its range [structure]",
            "glossary.md:5: reference `2` resolves to 2 declarations: billing/01-overview.md,"
                + " shipping/01-overview.md [references]");
  }

  @Test
  void customProfileListsThreeHooksAtMost() {
    Path profile =
        Path.of(System.getProperty("hodos.root")).resolve("examples/profiles/custom/profile.yml");

    assertThat(new ProfileLoader().load(profile).hooks()).hasSizeLessThanOrEqualTo(3);
  }

  @Test
  void adviseOnTheFixtureRecommendsMoveToOwnerQualifyReferenceAndRenameCollision()
      throws IOException {
    Path tree = new TestTreeBuilder(root).profiled("examples/profiles/custom", "shop");
    StringWriter out = new StringWriter();

    Hodos.commandLine().setOut(new PrintWriter(out)).execute("advise", tree.toString());

    assertThat(out.toString().lines())
        .filteredOn(line -> line.startsWith("- "))
        .extracting(line -> line.substring(2, line.indexOf(':')))
        .containsOnlyOnce("move-to-owner", "rename-collision")
        .contains("qualify-reference");
  }

  @Test
  void adviseOnTheFixtureQualifiesEachSectionInTheAliasItsFolderDeclares() throws IOException {
    Path tree = new TestTreeBuilder(root).profiled("examples/profiles/custom", "shop");
    StringWriter out = new StringWriter();

    Hodos.commandLine().setOut(new PrintWriter(out)).execute("advise", tree.toString());

    assertThat(out.toString().lines())
        .filteredOn(line -> line.startsWith("  change: write "))
        .filteredOn(line -> line.contains("`§2`"))
        .containsExactly(
            "  change: write the 1 mentions of `§2` in `billing/01-overview.md` as `Ledger §2`:"
                + " `shipping/01-overview.md` declares `§2` too",
            "  change: write each of the 1 mentions of `§2` in `glossary.md` as the one it means:"
                + " `Ledger §2` for `billing/01-overview.md`, `Parcel §2` for"
                + " `shipping/01-overview.md`");
  }
}
