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
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class ConfigurationAssemblyTest {

  @TempDir private Path root;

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
                + ": key `rots` is not one hodos knows; it knows: caps, code, exempt, index,"
                + " leak-terms, node-chars, page-lines, profile, roots, sentence-words");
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
}
