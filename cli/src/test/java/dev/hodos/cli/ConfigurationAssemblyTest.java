package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class ConfigurationAssemblyTest {

  @TempDir private Path root;

  @Test
  void aDirectoryWithoutConfigurationFileRunsTheGateOnItsDefaults() throws IOException {
    Files.writeString(root.resolve("README.md"), "[check](check.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly("README.md:1: link `check.md` reaches no file [links]");
  }

  @Test
  void aConfigurationNamingTheProfileOpenspecRunsAsNoFileDoes() throws IOException {
    Files.writeString(root.resolve("hodos.yml"), "profile: openspec\n");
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
            root.resolve("hodos.yml") + ": key `rots` is not one hodos knows; it knows: profile");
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
}
