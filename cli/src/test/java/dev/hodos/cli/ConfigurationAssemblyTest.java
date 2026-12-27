package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class ConfigurationAssemblyTest {

  @TempDir private Path root;

  @Test
  void sourcesOfAnOrganizationHoldTheCodeOfItsMountsSoOneCachedRunNeverOutlivesAnEdit()
      throws IOException {
    Files.writeString(
        root.resolve("hodos.yml"), "org:\n  mounts: {api: {path: code/api, module: Shop/Api}}\n");
    Files.createDirectories(root.resolve("code/api"));
    Files.writeString(root.resolve("code/api/A.java"), "class A {}\n");
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    var configuration = assembly.configuration(root);
    var files = assembly.tree(root, assembly.reader(root, configuration));

    assertThat(
            assembly
                .sources(
                    root,
                    configuration,
                    files,
                    assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()))
                .keySet())
        .contains("api/A.java");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "layers: {scip: ['index.scip']}|index.scip",
        "layers: {scip: ['*.scip']}|a.scip",
        "{}|app-index/app-index.json",
        "app-index: {path: cards}|cards/app-index.json"
      })
  void aChangedScipIndexOrStoredAppIndexChangesTheSourcesSoTheCachedGateReruns(
      String configuration, String file) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), configuration + "\n");
    Files.createDirectories(root.resolve(file).getParent());
    Files.write(root.resolve(file), new byte[] {1});
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    var read = assembly.configuration(root);
    var files = assembly.tree(root, assembly.reader(root, read));
    var symbols = assembly.symbols(root, read, CacheAssembly.off().declaredTypes());
    var before = assembly.sources(root, read, files, symbols);
    Files.write(root.resolve(file), new byte[] {2});

    assertThat(assembly.sources(root, read, files, symbols)).isNotEqualTo(before);
  }

  @ParameterizedTest
  @ValueSource(strings = {"notes.yml", "hodos.yml"})
  void aTreeWithoutConfigurationFileOrNamingTheProfileOpenspecRunsTheGateOnItsDefaults(String file)
      throws IOException {
    Files.writeString(root.resolve(file), "profile: openspec\n");
    Files.writeString(root.resolve("README.md"), "[check](check.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly("README.md:1: link `check.md` reaches no file [links]");
  }

  @Test
  void treeWithoutConfigurationRootsEverySpecAndActiveChangeAndExemptsArchivedOnes()
      throws IOException {
    Files.writeString(root.resolve("README.md"), "# routes\n");
    Files.createDirectories(root.resolve("openspec/specs/routes"));
    Files.writeString(
        root.resolve("openspec/specs/routes/spec.md"),
        """
        # Routes Specification

        ## Purpose
        Every route names its page.

        ## Requirements

        ### Requirement: A route names a page
        Every route SHALL name a page.
        #### Scenario: A route without a page
        - **WHEN** a route names no page **THEN** the route is reported
        """);
    Files.createDirectories(root.resolve("openspec/changes/abc-42/specs/routes"));
    Files.writeString(root.resolve("openspec/changes/abc-42/proposal.md"), "## Why\n\nRoutes.\n");
    Files.writeString(
        root.resolve("openspec/changes/abc-42/specs/routes/spec.md"),
        """
        ## ADDED Requirements

        ### Requirement: A route is new
        Every route SHALL be new.
        #### Scenario: A new route
        - **WHEN** a route is added
        - **THEN** it is new
        """);
    Files.createDirectories(
        root.resolve("openspec/changes/archive/2026-01-01-abc-41/specs/routes"));
    Files.writeString(
        root.resolve("openspec/changes/archive/2026-01-01-abc-41/proposal.md"), "## Why\n");
    Files.writeString(
        root.resolve("openspec/changes/archive/2026-01-01-abc-41/specs/routes/spec.md"),
        "## MODIFIED Requirements\n\n### Requirement: A route is gone\nNo route SHALL go.\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(out.toString()).isEmpty();
    assertThat(exit).isZero();
  }

  @Test
  void aChangelogPastEveryBudgetWithoutConfigurationGivesNoSizeFinding() throws IOException {
    Files.writeString(
        root.resolve("CHANGELOG.md"),
        "# Changelog\n\n## 2.0.0\n\n- "
            + "word ".repeat(45)
            + "ends here.\n"
            + "- a line\n".repeat(600));
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "size", root.toString());

    assertThat(out.toString()).isEmpty();
    assertThat(exit).isZero();
  }

  @Test
  void aKeyHodosDoesNotKnowExitsTwoNamingTheKeyAndTheFile() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "rots: [AGENTS.md]\n");
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();
    CommandLine hodos =
        Hodos.commandLine().setOut(new PrintWriter(out)).setErr(new PrintWriter(err));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString())
        .contains(
            root.resolve("hodos.yml")
                + ": key `rots` is not one hodos knows; it knows: agents, app-index, caps, code,"
                + " commands, corpus, embedding, enums, exempt, gating, hidden, index,"
                + " index-summaries, layers,"
                + " leak-terms, locales, markers, meaning, model, nav, navigability, node-chars,"
                + " org, page-lines, profile, proof, roots, rules, sentence-words, site-root,"
                + " site-urls");
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void aProfileHodosDoesNotHaveExitsTwoNamingItAndTheProfilesItHas() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: acme\n");
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("profile `acme` is not one hodos has; it has: openspec");
  }

  @Test
  void aGovernsKeyNamingNoCapabilityExitsTwoNamingTheKeyAndTheCapabilities() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/demo"));
    Files.writeString(
        root.resolve("openspec/specs/demo/spec.md"),
        "# demo Specification\n\n## Purpose\nHolds the demo.\n");
    Files.writeString(root.resolve("hodos.yml"), "code: {governs: {nav: ['openspec/**']}}\n");
    StringWriter err = new StringWriter();

    int exit = Hodos.commandLine().setErr(new PrintWriter(err)).execute("check", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString())
        .contains(
            "hodos.yml: key `code.governs.nav` names no capability; the capabilities are: demo");
  }

  @Test
  void aChangedDescriptorSetMakesTheIndexStale() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.createDirectories(root.resolve("api"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(root.resolve("hodos.yml"), "layers: {proto: ['api/*.binpb']}\n");
    Files.write(root.resolve("api/orders.binpb"), new byte[0]);
    Hodos.commandLine().execute("index", root.toString());
    byte[] written = Files.readAllBytes(root.resolve(".hodos/index.json"));
    Files.write(root.resolve("api/orders.binpb"), new byte[] {10, 0});

    Hodos.commandLine().execute("route", "gates", "--tree", root.toString());

    assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isNotEqualTo(written);
  }

  @Test
  void aSourceRootCreatedEmptyChangesTheSources() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(root.resolve("hodos.yml"), "code: {sources: [src/main/java]}\n");
    Hodos.commandLine().execute("index", root.toString());
    byte[] written = Files.readAllBytes(root.resolve(".hodos/index.json"));
    Files.createDirectories(root.resolve("src/main/java"));

    Hodos.commandLine().execute("route", "gates", "--tree", root.toString());

    assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isNotEqualTo(written);
  }
}
