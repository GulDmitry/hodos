package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

class GateCommandTest {

  @TempDir private Path root;

  @Test
  void aTreeWhoseLinksAllResolveExitsZeroAndPrintsNothing() throws IOException {
    Files.createDirectories(root.resolve("specs"));
    Files.writeString(root.resolve("README.md"), "# hodos\n\n[check](specs/check.md#purpose)\n");
    Files.writeString(root.resolve("specs/check.md"), "## Purpose\n\n[home](../README.md#hodos)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void aBrokenLinkExitsOneAndIsPrintedAsPathLineMessageAndGate() throws IOException {
    Files.writeString(
        root.resolve("README.md"), "# hodos\n\n[check](specs/check.md)\n\n[top](#install)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:3: link `specs/check.md` reaches no file [links]",
            "README.md:5: link `#install` reaches no heading `install` in README.md [links]");
  }

  @Test
  void aLinkToMissingHeadingIsPrintedNamingTheDocumentItMisses() throws IOException {
    Files.createDirectories(root.resolve("docs/rules"));
    Files.writeString(
        root.resolve("docs/README.md"), "# Docs\n\n[style](rules/style.md#Comments)\n");
    Files.writeString(root.resolve("docs/rules/style.md"), "## Comments\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "docs/README.md:3: link `rules/style.md#Comments` reaches no heading `Comments` in"
                + " docs/rules/style.md [links]");
  }

  @Test
  void aLinkToAnExplicitAnchorOfAnotherPageIsNotReported() throws IOException {
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(root.resolve("docs/install.md"), "Run it.\n\n<a id=\"install\"></a>\n");
    Files.writeString(root.resolve("README.md"), "[install](docs/install.md#install)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void anIdInsideFencedBlockIsNoAnchorAndTheLinkToItIsReported() throws IOException {
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(
        root.resolve("docs/install.md"), "Write:\n\n```\n<a id=\"install\"></a>\n```\n");
    Files.writeString(root.resolve("README.md"), "[install](docs/install.md#install)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: link `docs/install.md#install` reaches no heading `install` in"
                + " docs/install.md [links]");
  }

  @Test
  void aDestinationNoReaderCanFollowIsPrinted() throws IOException {
    Files.writeString(root.resolve("README.md"), "[read](<read me.md>)\n");
    Files.writeString(root.resolve("read me.md"), "");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: link `read me.md` is not a link a reader can follow [links]");
  }

  @Test
  void brokenLinksAreListedByPageThenLine() throws IOException {
    Files.writeString(root.resolve("a.md"), "[x](x.md)\n\n\n[y](y.md)\n");
    Files.writeString(root.resolve("b.md"), "# B\n[z](z.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "a.md:1: link `x.md` reaches no file [links]",
            "a.md:4: link `y.md` reaches no file [links]",
            "b.md:2: link `z.md` reaches no file [links]");
  }

  @Test
  void aDirectoryThatDoesNotExistExitsTwoAndIsNamed() {
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("check", "links", root.resolve("missing").toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("No directory to read: " + root.resolve("missing"));
  }

  @ParameterizedTest
  @CsvSource({
    "links, clean, 0",
    "links, broken-link, 1",
    "links, missing-heading, 1",
    "links, unfollowable, 1",
    "links, site-route, 0",
    "structure, clean, 0",
    "structure, duplicate-id, 1",
    "structure, unmatched-structure, 1",
    "structure, titled-spec, 0",
    "structure, lower-case-glossary, 0",
    "structure, proposal-table, 0",
    "structure, spec-prose-section, 0",
    "structure, live-delta-heading, 1",
    "reachable, clean, 0",
    "reachable, orphan-document, 1",
    "reachable, open-change, 0",
    "reachable, entry-files, 0",
    "reachable, program-files, 0",
    "reachable, code-path, 0",
    "reachable, site-route, 0",
    "reachable, folder-link, 0",
    "reachable, own-url, 0",
    "size, clean, 0",
    "size, page-lines, 1",
    "size, node-chars, 1",
    "size, sentence-words, 1",
    "size, key-lines, 0",
    "size, code-stop, 1",
    "size, wrapped-colon, 1",
    "size, br-lines, 0",
    "size, hard-break-lines, 0",
    "size, dated-line, 1",
    "size, later-line, 1",
    "lines, clean, 0",
    "lines, cited-source-line, 1",
    "lines, cited-line-word, 1",
    "lines, test-input-line, 0",
    "leaks, clean, 0",
    "leaks, term, 1",
    "hidden, clean, 0",
    "hidden, invisible, 1",
    "hidden, comment, 0",
    "hidden, entry-file, 1",
    "agents, clean, 0",
    "agents, limit, 1",
    "agents, import, 1",
    "agents, skill, 1",
    "references, clean, 0",
    "references, dangling-reference, 1",
    "references, ambiguous-reference, 1",
    "references, open-change, 0",
    "shape, clean, 0",
    "shape, no-scenario, 1",
    "shape, no-then, 1",
    "shape, no-purpose, 1",
    "shape, inline-then, 0",
    "duplicates, clean, 0",
    "duplicates, same-clauses, 1",
    "duplicates, same-title, 1",
    "index, clean, 0",
    "index, missing-row, 1",
    "index, listed-twice, 1",
    "index, drifted-purpose, 1",
    "index, no-capability-row, 1",
    "terms, clean, 0",
    "terms, undefined-term, 1",
    "terms, shared-word, 1",
    "terms, redefined-term, 1",
    "terms, out-of-reach, 1",
    "supersession, clean, 0",
    "supersession, cited-superseded, 1",
    "cycles, clean, 0",
    "cycles, supersedes, 1",
    "markers, clean, 0",
    "markers, marker, 1",
    "commands, clean, 0",
    "commands, missing-target, 1",
    "anchors, clean, 0",
    "anchors, unknown-id, 1",
    "supersession, dated-answer, 0",
    "symbols, clean, 0",
    "symbols, missing-symbol, 1",
    "symbols, unmatched-glob, 1",
    "symbols, unknown-capability, 2",
    "symbols, no-source-root, 0",
    "symbols, languages-clean, 0",
    "symbols, languages-missing, 1",
    "states, clean, 0",
    "states, unknown-state, 1",
    "states, dead-end, 1",
    "states, unreachable, 1",
    "outcomes, clean, 0",
    "outcomes, two-outcomes, 1",
    "operations, clean, 0",
    "operations, unspecified-operation, 1",
    "operations, missing-operation, 1",
    "operations, unparsable, 2",
    "rules, clean, 0",
    "rules, unmentioned-term, 1",
    "rules, unparsable, 2",
    "fields, clean, 0",
    "fields, missing-field, 1",
    "fields, nullability, 1",
    "fields, type-family, 1",
    "fields, unparsable, 2",
    "removed, clean, 0",
    "removed, outliving-operation, 1",
    "removed, outliving-message, 1",
    "removed, unparsable, 2",
    "enums, clean, 0",
    "enums, missing-value, 1",
    "enums, catalog-value, 1",
    "meaning, clean, 0",
    "meaning, no-model, 2",
    "meaning, gating-under-floor, 2",
    "copy, clean, 0",
    "copy, missing-locale, 1",
    "copy, unparsable, 2",
    "navigability, clean, 0",
    "navigability, ambiguous-text, 0",
    "navigability, deep, 0",
    "navigability, fan-out, 0",
    "navigability, gating, 1",
    "generated, clean, 0",
    "generated, stale-page, 1",
    "generated, edited-page, 1",
    "correspondence, clean, 0",
    "correspondence, unmounted, 1",
    "evidence, clean, 0",
    "evidence, unaccepted-draft, 1",
    "app-index, clean, 0",
    "app-index, none, 0",
    "app-index, stale, 1",
    "app-index, dangling, 1",
    "app-index, unreadable, 1"
  })
  void plantedDefectGivesExactlyItsFindingAndTheCleanTreeNone(String gate, String plant, int code)
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand(gate + "/" + plant);
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", gate, tree.toString());

    assertThat(exit).isEqualTo(code);
    assertThat(out.toString()).isEqualTo(Files.readString(tree.resolve("expected.txt")));
  }

  @Test
  void theVersionOutsidePackagedJarIsNamedDevelopment() {
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("--version");

    assertThat(exit).isZero();
    assertThat(out.toString()).isEqualToIgnoringNewLines("development");
  }
}
