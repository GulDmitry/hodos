package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PitestDiffTest {

  @TempDir private Path directory;

  @Test
  void aSurvivorOnChangedLineFailsTheRunNamingItsClassLineAndMutator() throws IOException {
    Path diff = Files.writeString(directory.resolve("diff.txt"), "");
    Path untracked =
        Files.writeString(
            directory.resolve("untracked.txt"),
            "check/src/main/java/dev/hodos/check/LinksGate.java\n");
    Path register =
        Files.writeString(directory.resolve("mutants.tsv"), "class\tmethod\tmutator\treason\n");
    Path report =
        Files.writeString(
            directory.resolve("mutations.xml"),
            """
            <mutations partial="true">
            <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.NegateConditionalsMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>negated conditional</description></mutation>
            </mutations>
            """);

    assertThatThrownBy(() ->
            PitestDiff.main(
                new String[] {
                  diff.toString(), untracked.toString(), register.toString(), report.toString()
                }))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(
            "mutants on changed lines no test kills:\n"
                + "  dev.hodos.check.LinksGate:42 NegateConditionalsMutator SURVIVED in check:"
                + " negated conditional");
  }

  @Test
  void aRunWithoutSurvivorOnChangedLinePasses() throws IOException {
    Path diff = Files.writeString(directory.resolve("diff.txt"), "");
    Path untracked = Files.writeString(directory.resolve("untracked.txt"), "");
    Path register =
        Files.writeString(directory.resolve("mutants.tsv"), "class\tmethod\tmutator\treason\n");
    Path report =
        Files.writeString(
            directory.resolve("mutations.xml"),
            """
            <mutations partial="true">
            <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.NegateConditionalsMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>negated conditional</description></mutation>
            </mutations>
            """);

    assertThatCode(() ->
            PitestDiff.main(
                new String[] {
                  diff.toString(), untracked.toString(), register.toString(), report.toString()
                }))
        .doesNotThrowAnyException();
  }

  @Test
  void anUnreadableFileFailsTheRunNamingIt() {
    String missing = directory.resolve("diff.txt").toString();

    assertThatThrownBy(() -> PitestDiff.main(new String[] {missing, missing, missing}))
        .hasMessage("Cannot read " + missing);
  }

  @Test
  void aModuleWhoseChangedClassesGiveNoMutantWritesNoReportAndPasses() throws IOException {
    Path diff = Files.writeString(directory.resolve("diff.txt"), "");
    Path untracked =
        Files.writeString(
            directory.resolve("untracked.txt"),
            "core/src/main/java/dev/hodos/core/gate/Gate.java\n");
    Path register =
        Files.writeString(directory.resolve("mutants.tsv"), "class\tmethod\tmutator\treason\n");

    assertThatCode(() ->
            PitestDiff.main(
                new String[] {
                  diff.toString(),
                  untracked.toString(),
                  register.toString(),
                  directory.resolve("mutations.xml").toString()
                }))
        .doesNotThrowAnyException();
  }
}
