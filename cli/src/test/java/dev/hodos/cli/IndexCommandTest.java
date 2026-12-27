package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class IndexCommandTest {

  @Nested
  class Writing {

    @TempDir private Path root;
    @TempDir private Path other;

    @Test
    void indexTwiceOverUnchangedTreeWritesEqualBytes() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          #### Scenario: Pure
          - **WHEN** a gate runs
          - **THEN** it reads [the tree](../a.md)
          """);
      Hodos.commandLine()
          .setOut(new PrintWriter(new StringWriter()))
          .execute("index", root.toString());
      byte[] first = Files.readAllBytes(root.resolve(".hodos/index.json"));

      int exit =
          Hodos.commandLine()
              .setOut(new PrintWriter(new StringWriter()))
              .execute("index", root.toString());

      assertThat(exit).isZero();
      assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isEqualTo(first);
    }

    @Test
    void noEmbeddingModelConfiguredWritesNoVectors() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);

      Hodos.commandLine()
          .setOut(new PrintWriter(new StringWriter()))
          .execute("search", "gate", "--tree", root.toString());

      assertThat(root.resolve(".hodos/vectors.json")).doesNotExist();
    }

    @Test
    void sameTreeUnderAnotherWorkingDirectoryGivesTheSameFile() throws IOException {
      String spec =
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """;
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(root.resolve("openspec/specs/check/spec.md"), spec);
      Files.createDirectories(other.resolve("openspec/specs/check"));
      Files.writeString(other.resolve("openspec/specs/check/spec.md"), spec);
      Hodos.commandLine()
          .setOut(new PrintWriter(new StringWriter()))
          .execute("index", root.toString());

      Hodos.commandLine()
          .setOut(new PrintWriter(new StringWriter()))
          .execute("index", other.toString());

      assertThat(Files.readString(other.resolve(".hodos/index.json")))
          .isEqualTo(Files.readString(root.resolve(".hodos/index.json")))
          .doesNotContain(root.toString(), other.toString());
    }

    @Test
    void indexOverStoredIndexOfTheSameTreeCompilesItAgain() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Hodos.commandLine()
          .setOut(new PrintWriter(new StringWriter()))
          .execute("index", root.toString());
      Path file = root.resolve(".hodos/index.json");
      String first = Files.readString(file);
      Files.writeString(file, first.replace("A gate SHALL read.", "A gate SHALL lie."));

      Hodos.commandLine()
          .setOut(new PrintWriter(new StringWriter()))
          .execute("index", root.toString());

      assertThat(Files.readString(file)).isEqualTo(first);
    }

    @Test
    void noCacheStillWritesTheIndex() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);

      int exit =
          Hodos.commandLine()
              .setOut(new PrintWriter(new StringWriter()))
              .execute("index", "--no-cache", root.toString());

      assertThat(exit).isZero();
      assertThat(root.resolve(".hodos/index.json")).exists();
      assertThat(root.resolve(".hodos/cache")).doesNotExist();
    }
  }

  @Nested
  class Configuration {

    @TempDir private Path root;

    @Test
    void profileTheLoaderRefusesExitsTwoNamingWhatItLacks() throws IOException {
      Files.createDirectories(root.resolve("profiles/shop"));
      Files.writeString(root.resolve("profiles/shop/profile.yml"), "profile: shop\n");
      Files.writeString(root.resolve("hodos.yml"), "profile: shop\n");
      StringWriter err = new StringWriter();

      int exit = Hodos.commandLine().setErr(new PrintWriter(err)).execute("index", root.toString());

      assertThat(exit).isEqualTo(2);
      assertThat(err.toString()).contains("profile.yml: required property 'version' not found");
    }

    @Test
    void governsKeyNamingNoCapabilityExitsTwoNamingTheKey() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Files.writeString(root.resolve("hodos.yml"), "code: {governs: {nav: ['nav/**']}}\n");
      StringWriter err = new StringWriter();

      int exit = Hodos.commandLine().setErr(new PrintWriter(err)).execute("index", root.toString());

      assertThat(exit).isEqualTo(2);
      assertThat(err.toString()).contains("key `code.governs.nav` names no capability");
    }

    @Test
    void fileAddedUnderGovernsGlobAfterTheIndexWasWrittenRebuildsTheIndexForTheNextVerb()
        throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.createDirectories(root.resolve("tools"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Files.writeString(root.resolve("hodos.yml"), "code: {governs: {check: ['tools/**']}}\n");
      Hodos.commandLine().execute("index", root.toString());
      byte[] written = Files.readAllBytes(root.resolve(".hodos/index.json"));
      Files.writeString(root.resolve("tools/run.sh"), "echo\n");

      Hodos.commandLine().execute("route", "gates", "--tree", root.toString());

      assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isNotEqualTo(written);
    }
  }

  @Nested
  class Staleness {

    @TempDir private Path root;

    @Test
    void aChangedDescriptorSetMakesTheIndexStale() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.createDirectories(root.resolve("api"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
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
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Files.writeString(root.resolve("hodos.yml"), "code: {sources: [src/main/java]}\n");
      Hodos.commandLine().execute("index", root.toString());
      byte[] written = Files.readAllBytes(root.resolve(".hodos/index.json"));
      Files.createDirectories(root.resolve("src/main/java"));

      Hodos.commandLine().execute("route", "gates", "--tree", root.toString());

      assertThat(Files.readAllBytes(root.resolve(".hodos/index.json"))).isNotEqualTo(written);
    }
  }

  @Nested
  class Printing {

    @TempDir private Path root;

    @Test
    void whenTheIdsAlonePassTheCapThenHodosIndexExitsZeroAndPrintsEveryIdWithNoSummary()
        throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Files.writeString(root.resolve("hodos.yml"), "caps: {flat-index-tokens: 5}\n");
      StringWriter out = new StringWriter();
      StringWriter err = new StringWriter();
      CommandLine hodos =
          Hodos.commandLine().setOut(new PrintWriter(out)).setErr(new PrintWriter(err));

      int exit = hodos.execute("index", root.toString());

      assertThat(exit).isZero();
      assertThat(out.toString()).isEqualTo("check#requirement:gates\n");
      assertThat(err.toString()).isEmpty();
    }

    @Test
    void flatIndexUnderItsCapIsPrintedOneLinePerRequirement() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      StringWriter out = new StringWriter();

      int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute("index", root.toString());

      assertThat(exit).isZero();
      assertThat(out.toString()).isEqualTo("check#requirement:gates A gate SHALL read.\n");
    }

    @Test
    void specUnderProfileFixturesGivesNoLineOfTheFlatIndex() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Path fixture = root.resolve("profiles/openspec/fixtures/one/specs/links/spec.md");
      Files.createDirectories(fixture.getParent());
      Files.writeString(
          fixture, "# links Specification\n\n### Requirement: Links\nA link SHALL reach.\n");
      StringWriter out = new StringWriter();

      Hodos.commandLine().setOut(new PrintWriter(out)).execute("index", root.toString());

      assertThat(out.toString()).isEqualTo("check#requirement:gates A gate SHALL read.\n");
    }

    @Test
    void shapeIdsPrintsTheIdsOnlyIndex() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      StringWriter out = new StringWriter();

      int exit =
          Hodos.commandLine()
              .setOut(new PrintWriter(out))
              .execute("index", "--shape", "ids", root.toString());

      assertThat(exit).isZero();
      assertThat(out.toString()).isEqualTo("check#requirement:gates\n");
    }

    @Test
    void unknownShapeExitsTwoAndStandardErrorNamesEveryShape() {
      StringWriter err = new StringWriter();

      int exit =
          Hodos.commandLine()
              .setErr(new PrintWriter(err))
              .execute("index", "--shape", "tiny", root.toString());

      assertThat(exit).isEqualTo(2);
      assertThat(err.toString()).contains("full", "ids", "grouped", "terms", "capability-prefix");
    }
  }
}
