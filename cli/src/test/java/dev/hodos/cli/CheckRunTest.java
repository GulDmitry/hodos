package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.contentOf;

import dev.hodos.adapter.java.DeclaredTypes;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.sarif.FindingsSarif;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.cli.compose.Gates;
import dev.hodos.core.cache.NoCache;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class CheckRunTest {

  @TempDir private Path root;

  @Test
  void formatSarifPrintsOneLogHoldingTheBrokenLinkAsResult() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", "--format", "sarif", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString())
        .startsWith("{\n  \"$schema\" : \"https://docs.oasis-open.org/sarif/")
        .contains(
            "\"ruleId\" : \"links\"",
            "\"text\" : \"link `missing.md` reaches no file\"",
            "\"uri\" : \"README.md\"",
            "\"startLine\" : 1",
            "\"id\" : \"navigability\"");
  }

  @Test
  void fixedAdvisoryFindingAfterFreezeLeavesNoStaleEntryAndExitIsZero() throws IOException {
    Files.writeString(root.resolve("README.md"), "[details](a.md)\n[details](b.md)\n");
    Files.writeString(root.resolve("a.md"), "# A\n");
    Files.writeString(root.resolve("b.md"), "# B\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("README.md"), "[a](a.md)\n[b](b.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void advisoryFindingBesideBrokenLinkBothPrintedAndExitIsOne() throws IOException {
    Files.writeString(
        root.resolve("README.md"), "[details](a.md)\n[details](b.md)\n[gone](missing.md)\n");
    Files.writeString(root.resolve("a.md"), "# A\n");
    Files.writeString(root.resolve("b.md"), "# B\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: link text `details` leads to 2 files on one page: `a.md`, `b.md`"
                + " [navigability, advisory]",
            "README.md:3: link `missing.md` reaches no file [links]");
  }

  @Test
  void checkOverAnOrganizationWhoseCodeLostAnOperationExitsOneNamingThePage()
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("generated/stale-page");
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute("check", tree.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .contains(
            "organization/business/checkout/general/facts.md:1: generated-stale: fact"
                + " `#operation:spring:shop-api/POST /orders` is no longer read from the code;"
                + " run `hodos org generate` [generated]");
  }

  @Test
  void everyFileOfPlantedTreeIsNeededForItsFinding() throws IOException, URISyntaxException {
    Path stand = Path.of(Objects.requireNonNull(getClass().getResource("/.stand")).toURI());
    List<Path> trees;
    try (Stream<Path> walk = Files.walk(stand)) {
      trees =
          walk.filter(Files::isRegularFile)
              .map(stand::relativize)
              .filter(file -> file.getNameCount() > 2 && !file.endsWith("expected.txt"))
              .filter(
                  file -> stand.resolve(file.subpath(0, 2) + "/expected.txt").toFile().length() > 0)
              .map(file ->
                  new TestTreeBuilder(root.resolve(file.toString()))
                      .standWithout(
                          file.subpath(0, 2).toString(),
                          file.subpath(2, file.getNameCount()).toString()))
              .toList();
    }

    assertThat(trees)
        .filteredOn(tree -> {
          StringWriter out = new StringWriter();
          Path file = root.relativize(tree);
          Hodos.commandLine()
              .setOut(new PrintWriter(out))
              .execute("check", file.getName(0).toString(), tree.toString());
          return out.toString()
              .equals(contentOf(stand.resolve(file.subpath(0, 2) + "/expected.txt").toFile()));
        })
        .filteredOn(tree -> {
          Path file = root.relativize(tree);
          Path whole =
              new TestTreeBuilder(tree.resolveSibling(file.getFileName() + "~"))
                  .standWithout(file.subpath(0, 2).toString(), "expected.txt");
          return Hodos.commandLine().execute("check", file.getName(0).toString(), tree.toString())
              == Hodos.commandLine().execute("check", file.getName(0).toString(), whole.toString());
        })
        .isEmpty();
  }

  @Test
  void twoRouteFilesDeclaringOnePathAreOneFindingAndTheRunEndsNormally() throws IOException {
    Files.createDirectories(root.resolve("code/web/app"));
    Files.writeString(root.resolve("README.md"), "# Shop\n");
    Files.writeString(
        root.resolve("code/web/app/app.routes.ts"),
        "export const routes: Routes = [{ path: 'home' }];\n");
    Files.writeString(
        root.resolve("code/web/app/other.routes.ts"),
        "export const other: Routes = [{ path: 'home' }];\n");
    Files.writeString(
        root.resolve("hodos.yml"),
        """
        index: README.md
        org:
          mounts:
            web: {path: code/web, module: Shop/Web}
        """);
    StringWriter out = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(out))
            .execute("check", "--color", "never", root.toString());

    assertThat(exit).isEqualTo(1);
    assertThat(out.toString()).contains("declared 2 times");
  }

  @ParameterizedTest
  @MethodSource("dev.hodos.cli.TestTreeBuilder#pageGateFixtures")
  void whenPageGateRunsPageByPageThenItsFindingsEqualItsWholeTreeFindings(String id, String fixture)
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand(fixture);
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(tree);
    ProfileReader reader = assembly.reader(tree, configuration);
    SpecTree specs =
        assembly.coded(
            tree,
            configuration,
            assembly.tree(tree, reader),
            assembly.symbols(tree, configuration, new DeclaredTypes(new NoCache(), "test")));
    PageGate gate =
        (PageGate) new Gates(configuration, reader, tree).select(Set.of(id), List.of()).getFirst();

    List<Finding> pageByPage =
        specs.pages().stream().flatMap(path -> gate.run(specs, path).findings().stream()).toList();

    FindingsSarif sarif = new FindingsSarif("test", Gates.descriptions());
    assertThat(sarif.write(pageByPage)).isEqualTo(sarif.write(gate.run(specs).findings()));
    assertThat(
            String.join("", pageByPage.stream().map(finding -> finding.printed() + "\n").toList()))
        .isEqualTo(Files.readString(tree.resolve("expected.txt")));
  }

  @Nested
  class Colour {

    @TempDir private Path root;

    @Test
    void aFindingWithColourAlwaysEqualsTheNeverLineOnceTheEscapesAreRemoved() throws IOException {
      Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
      StringWriter coloured = new StringWriter();
      StringWriter plain = new StringWriter();

      Hodos.commandLine()
          .setOut(new PrintWriter(coloured))
          .execute("check", "--color", "always", root.toString());
      Hodos.commandLine()
          .setOut(new PrintWriter(plain))
          .execute("check", "--color", "never", root.toString());

      assertThat(coloured.toString()).contains("\u001b[");
      assertThat(plain.toString()).doesNotContain("\u001b");
      assertThat(coloured.toString().replaceAll("\u001b\\[[0-9;]*m", ""))
          .isEqualTo(plain.toString());
    }

    @Test
    void aFindingHasItsPathAndLineBoldAndItsGateFaint() throws IOException {
      Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
      StringWriter out = new StringWriter();

      Hodos.commandLine()
          .setOut(new PrintWriter(out))
          .execute("check", "--color", "always", root.toString());

      assertThat(out.toString())
          .startsWith("\u001b[1mREADME.md:1\u001b[21m")
          .contains("\u001b[2m[links]\u001b[22m");
    }

    @Test
    void theColourFlagBeforeTheCommandColoursToo() throws IOException {
      Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
      StringWriter out = new StringWriter();

      Hodos.commandLine()
          .setOut(new PrintWriter(out))
          .execute("--color", "always", "check", root.toString());

      assertThat(out.toString()).contains("\u001b[");
    }

    @ParameterizedTest
    @ValueSource(strings = {"json", "sarif"})
    void aMachineFormatWithColourAlwaysHoldsNoEscape(String format) throws IOException {
      Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
      StringWriter out = new StringWriter();

      Hodos.commandLine()
          .setOut(new PrintWriter(out))
          .execute("check", "--color", "always", "--format", format, root.toString());

      assertThat(out.toString()).isNotEmpty().doesNotContain("\u001b");
    }
  }
}
