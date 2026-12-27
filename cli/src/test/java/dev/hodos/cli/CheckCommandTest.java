package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class CheckCommandTest {

  @TempDir private Path root;

  @Test
  void brokenLinkOrphanDocumentAndLinterDiagnosticAreAllPrintedAndExitIsOne() throws IOException {
    Files.writeString(root.resolve("README.md"), "# hodos\n\n[gone](missing.md)\n");
    Files.writeString(root.resolve("notes.md"), "# Notes\n");
    Files.writeString(root.resolve("hodos.yml"), "agents: {report: agnix.json}\n");
    Files.writeString(
        root.resolve("agnix.json"),
        """
        {"version": "0.66.2", "diagnostics": [
          {"level": "error", "rule": "AS-002", "file": "skills/review/SKILL.md", "line": 1,
           "column": 1, "message": "Skill front matter lacks `name`"}]}
        """);
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:3: link `missing.md` reaches no file [links]",
            "notes.md:1: document `notes.md` is linked from no document a root reaches"
                + " [reachable]",
            "skills/review/SKILL.md:1: Skill front matter lacks `name` (agnix AS-002) [agents]");
  }

  @Test
  void whenThePathIsEmptyThenTheNoLinterNoticeAndAnotherGatesFindingBothPrint() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();
    CommandLine hodos =
        Hodos.commandLine(Map.of("PATH", ""), false, InstantSource.fixed(Instant.EPOCH))
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(err));

    int exit = hodos.execute("check", root.toString(), "--no-cache");

    assertThat(exit).isOne();
    assertThat(out.toString())
        .isEqualTo("README.md:1: link `missing.md` reaches no file [links]\n");
    assertThat(err.toString()).contains("the agents gate did not run: no agnix on the PATH");
  }

  @Test
  void formatJsonPrintsOneDocumentWhoseFindingsHoldGatePathLineMessageAndAdvisoryMark()
      throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "--format", "json", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString())
        .isEqualTo(
            """
            {
              "findings" : [ {
                "gate" : "links",
                "path" : "README.md",
                "line" : 1,
                "message" : "link `missing.md` reaches no file",
                "advisory" : false
              } ]
            }
            """);
  }

  @Test
  void gateNeedingFactTheProfileLacksReportsNothingAndSaysSoOnce() throws IOException {
    Files.writeString(root.resolve("README.md"), "# hodos\n");
    Files.writeString(root.resolve("hodos.yml"), "profile: pages\n");
    Files.createDirectories(root.resolve("profiles/pages"));
    Files.writeString(
        root.resolve("profiles/pages/profile.yml"),
        "{profile: pages, version: 1, schema: hodos-profile/1}");
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();
    CommandLine hodos =
        Hodos.commandLine().setOut(new PrintWriter(out)).setErr(new PrintWriter(err));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
    assertThat(err.toString().lines())
        .containsOnlyOnce(
            "the profile gives no requirements, so only documents were checked for reach");
  }

  @Test
  void helpOfCheckListsEveryGateWithWhatItHolds() {
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "--help");

    assertThat(exit).isZero();
    assertThat(out.toString())
        .contains(
            "links",
            "Every relative link and anchor resolves.",
            "structure",
            "reachable",
            "size",
            "lines",
            "leaks");
  }

  @Test
  void frozenFindingThreeLinesLowerIsLeftOutAndExitIsZero() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("README.md"), "# hodos\n\nThe tree.\n[gone](missing.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isZero();
    assertThat(out.toString()).isEmpty();
  }

  @Test
  void findingTheBaselineLacksIsTheOnlyOneReportedAndExitIsOne() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n[new](other.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly("README.md:2: link `other.md` reaches no file [links]");
  }

  @Test
  void fixedStoredFindingGivesOneStaleBaselineNamingItsEntry() throws IOException {
    Files.writeString(root.resolve("README.md"), "[gone](missing.md)\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    Files.writeString(root.resolve("missing.md"), "[home](README.md)\n");
    StringWriter out = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setOut(new PrintWriter(out));

    int exit = hodos.execute("check", "links", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString().lines())
        .containsExactly(
            "README.md:1: entry of gate `links` matches no finding: link `missing.md` reaches no"
                + " file [baseline]");
  }

  @Test
  void freezeTwiceOverUnchangedTreeWritesEqualBytes() throws IOException {
    Files.writeString(root.resolve("README.md"), "[b](b.md)\n[a](a.md)\n");
    Files.writeString(root.resolve("notes.md"), "# Notes\n");
    Hodos.commandLine().execute("check", "--freeze", root.toString());
    byte[] first = Files.readAllBytes(root.resolve("hodos-baseline.json"));

    int exit = Hodos.commandLine().execute("check", "--freeze", root.toString());

    assertThat(exit).isZero();
    assertThat(root.resolve("hodos-baseline.json")).hasBinaryContent(first);
  }

  @Test
  void leakTermsFileGitDoesNotIgnoreExitsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve("README.md"), "# hodos\n");
    Files.writeString(root.resolve("leak-terms.local.txt"), "ACME\n");
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("check", "leaks", root.toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString())
        .contains(
            root.resolve("leak-terms.local.txt")
                + ": the leak terms file is not ignored by git, so its terms would be tracked");
  }

  @Test
  void directoryThatDoesNotExistExitsTwoAndIsNamed() {
    StringWriter err = new StringWriter();
    CommandLine hodos = Hodos.commandLine().setErr(new PrintWriter(err));

    int exit = hodos.execute("check", root.resolve("missing").toString());

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("No directory to read: " + root.resolve("missing"));
  }
}
