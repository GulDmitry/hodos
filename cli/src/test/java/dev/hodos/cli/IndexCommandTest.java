package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Set;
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
      String first = TestIndexFolderBuilder.bytes(root);

      int exit =
          Hodos.commandLine()
              .setOut(new PrintWriter(new StringWriter()))
              .execute("index", root.toString());

      assertThat(exit).isZero();
      assertThat(TestIndexFolderBuilder.bytes(root)).isEqualTo(first);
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

      assertThat(TestIndexFolderBuilder.bytes(other))
          .isEqualTo(TestIndexFolderBuilder.bytes(root))
          .doesNotContain(root.toString(), other.toString());
    }

    @Test
    void rebuildOverStoredIndexOfTheSameTreeCompilesItAgain() throws IOException {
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
      Path file = root.resolve(".hodos/index/nodes.tbl");
      String first = TestIndexFolderBuilder.bytes(root);
      Files.writeString(
          file, Files.readString(file).replace("A gate SHALL read.", "A gate SHALL lie."));

      Hodos.commandLine()
          .setOut(new PrintWriter(new StringWriter()))
          .execute("index", "--rebuild", root.toString());

      assertThat(TestIndexFolderBuilder.bytes(root)).isEqualTo(first);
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
      assertThat(root.resolve(".hodos/index/meta.json")).exists();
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
      String written = TestIndexFolderBuilder.bytes(root);
      Files.writeString(root.resolve("tools/run.sh"), "echo\n");

      Hodos.commandLine().execute("route", "gates", "--tree", root.toString());

      assertThat(TestIndexFolderBuilder.bytes(root)).isNotEqualTo(written);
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
      String written = TestIndexFolderBuilder.bytes(root);
      Files.write(root.resolve("api/orders.binpb"), new byte[] {10, 0});

      Hodos.commandLine().execute("route", "gates", "--tree", root.toString());

      assertThat(TestIndexFolderBuilder.bytes(root)).isNotEqualTo(written);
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
      String written = TestIndexFolderBuilder.bytes(root);
      Files.createDirectories(root.resolve("src/main/java"));

      Hodos.commandLine().execute("route", "gates", "--tree", root.toString());

      assertThat(TestIndexFolderBuilder.bytes(root)).isNotEqualTo(written);
    }
  }

  @Nested
  class Printing {

    @TempDir private Path root;
    @TempDir private Path other;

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
    void readOnlyTreeWithTheStateFolderElsewhereAnswersAndGainsNoFile() throws IOException {
      Path check = root.resolve("openspec/specs/check");
      Path specs = root.resolve("openspec/specs");
      Path openspec = root.resolve("openspec");
      Files.createDirectories(check);
      Files.writeString(
          check.resolve("spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Set<PosixFilePermission> locked = PosixFilePermissions.fromString("r-xr-xr-x");
      final Set<PosixFilePermission> open = PosixFilePermissions.fromString("rwxr-xr-x");
      final StringWriter indexed = new StringWriter();
      final StringWriter searched = new StringWriter();
      final StringWriter opened = new StringWriter();
      final StringWriter err = new StringWriter();
      final int indexExit;
      final int searchExit;
      final int openExit;
      Files.setPosixFilePermissions(check, locked);
      Files.setPosixFilePermissions(specs, locked);
      Files.setPosixFilePermissions(openspec, locked);
      Files.setPosixFilePermissions(root, locked);
      try {
        CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));
        indexExit =
            hodos
                .setOut(new PrintWriter(indexed))
                .execute("index", "--state", other.toString(), root.toString());
        searchExit =
            hodos
                .setOut(new PrintWriter(searched))
                .execute("search", "gate", "--state", other.toString(), "--tree", root.toString());
        openExit =
            hodos
                .setOut(new PrintWriter(opened))
                .execute(
                    "open",
                    "check#requirement:gates",
                    "--state",
                    other.toString(),
                    "--tree",
                    root.toString());
      } finally {
        Files.setPosixFilePermissions(root, open);
        Files.setPosixFilePermissions(openspec, open);
        Files.setPosixFilePermissions(specs, open);
        Files.setPosixFilePermissions(check, open);
      }

      assertThat(err.toString()).isEmpty();
      assertThat(indexExit).isZero();
      assertThat(searchExit).isZero();
      assertThat(openExit).isZero();
      assertThat(indexed.toString()).isEqualTo("check#requirement:gates A gate SHALL read.\n");
      assertThat(searched.toString()).contains("check#requirement:gates");
      assertThat(opened.toString()).contains("A gate SHALL read.");
      assertThat(root.resolve(".hodos")).doesNotExist();
      assertThat(other.resolve("index")).isDirectory();
    }

    @Test
    void configNamingFileOutsideTheTreeAppliesItsSettings() throws IOException {
      Files.createDirectories(root.resolve("openspec/specs/check"));
      Files.writeString(
          root.resolve("openspec/specs/check/spec.md"),
          """
          # check Specification

          ## Requirements

          ### Requirement: Gates
          A gate SHALL read.
          """);
      Files.writeString(other.resolve("hodos.yml"), "caps: {flat-index-tokens: 5}\n");
      StringWriter out = new StringWriter();

      int exit =
          Hodos.commandLine()
              .setOut(new PrintWriter(out))
              .execute("index", "--config", other.resolve("hodos.yml").toString(), root.toString());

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
