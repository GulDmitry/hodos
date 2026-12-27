package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class SurvivorsTest {

  @Test
  void aSurvivorOnChangedLineIsNamedWithClassLineAndMutator() {
    Survivors survivors =
        new Survivors(
            ChangedLines.of("", List.of("check/src/main/java/dev/hodos/check/LinksGate.java")),
            "class\tmethod\tmutator\treason\n");

    List<String> findings =
        survivors.on(
            List.of(
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <mutations partial="true">
                <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate$Target</mutatedClass><mutatedMethod>resolve</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.NegateConditionalsMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>negated conditional</description></mutation>
                <mutation detected='false' status='NO_COVERAGE' numberOfTestsRun='0'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()V</methodDescription><lineNumber>17</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.VoidMethodCallMutator</mutator><indexes><index>3</index></indexes><blocks><block>0</block></blocks><killingTest/><description>removed call to report</description></mutation>
                <mutation detected='true' status='KILLED' numberOfTestsRun='1'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()V</methodDescription><lineNumber>18</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.returns.EmptyObjectReturnValsMutator</mutator><indexes><index>4</index></indexes><blocks><block>0</block></blocks><killingTest>dev.hodos.check.LinksGateTest</killingTest><description>replaced return value with empty</description></mutation>
                </mutations>
                """));

    assertThat(findings)
        .containsExactly(
            "dev.hodos.check.LinksGate$Target:42 NegateConditionalsMutator SURVIVED in resolve:"
                + " negated conditional",
            "dev.hodos.check.LinksGate:17 VoidMethodCallMutator NO_COVERAGE in check:"
                + " removed call to report");
  }

  @Test
  void aSurvivorOnUntouchedLineIsNotReported() {
    Survivors survivors =
        new Survivors(
            ChangedLines.of(
                """
                diff --git a/check/src/main/java/dev/hodos/check/LinksGate.java b/check/src/main/java/dev/hodos/check/LinksGate.java
                --- a/check/src/main/java/dev/hodos/check/LinksGate.java
                +++ b/check/src/main/java/dev/hodos/check/LinksGate.java
                @@ -10,0 +11 @@ final class LinksGate {
                +  int width;
                """,
                List.of()),
            "class\tmethod\tmutator\treason\n");

    List<String> findings =
        survivors.on(
            List.of(
                """
                <mutations partial="true">
                <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.NegateConditionalsMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>negated conditional</description></mutation>
                <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>Links.java</sourceFile><mutatedClass>dev.hodos.check.Links</mutatedClass><mutatedMethod>of</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>11</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.NegateConditionalsMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>negated conditional</description></mutation>
                </mutations>
                """));

    assertThat(findings).isEmpty();
  }

  @Test
  void noChangedLineGivesNoSurvivor() {
    Survivors survivors =
        new Survivors(ChangedLines.of("", List.of()), "class\tmethod\tmutator\treason\n");

    List<String> findings =
        survivors.on(
            List.of(
                """
                <mutations partial="true">
                <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.NegateConditionalsMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>negated conditional</description></mutation>
                </mutations>
                """));

    assertThat(findings).isEmpty();
  }

  @Test
  void aSurvivorWithRegisterRowIsNotReported() {
    Survivors survivors =
        new Survivors(
            ChangedLines.of("", List.of("check/src/main/java/dev/hodos/check/LinksGate.java")),
            """
            class\tmethod\tmutator\treason

            dev.hodos.check.LinksGate\tcheck\tConditionalsBoundaryMutator\tthe bound is one past the last index either way
            """);

    List<String> findings =
        survivors.on(
            List.of(
                """
                <mutations partial="true">
                <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.ConditionalsBoundaryMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>changed conditional boundary</description></mutation>
                <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>report</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>50</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.ConditionalsBoundaryMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>changed conditional boundary</description></mutation>
                </mutations>
                """));

    assertThat(findings)
        .containsExactly(
            "dev.hodos.check.LinksGate:50 ConditionalsBoundaryMutator SURVIVED in report:"
                + " changed conditional boundary");
  }

  @Test
  void aRegisterRowWhoseMutantWasNeverRunIsNotReportedStale() {
    Survivors survivors =
        new Survivors(
            ChangedLines.of("", List.of()),
            """
            class\tmethod\tmutator\treason
            dev.hodos.check.LinksGate\treport\tConditionalsBoundaryMutator\tthe count is never negative
            """);

    List<String> findings =
        survivors.on(
            List.of(
                """
                <mutations partial="true">
                <mutation detected='true' status='KILLED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.ConditionalsBoundaryMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest>dev.hodos.check.LinksGateTest</killingTest><description>changed conditional boundary</description></mutation>
                </mutations>
                """));

    assertThat(findings).isEmpty();
  }

  @Test
  void aRegisterRowNoSurvivorMatchesIsReportedStale() {
    Survivors survivors =
        new Survivors(
            ChangedLines.of("", List.of()),
            """
            class\tmethod\tmutator\treason
            dev.hodos.check.LinksGate\tcheck\tConditionalsBoundaryMutator\tthe bound is one past the last index either way
            dev.hodos.check.LinksGate\treport\tConditionalsBoundaryMutator\tthe count is never negative
            dev.hodos.core.Link\tof\tNegateConditionalsMutator\tan empty target is the same file
            """);

    List<String> findings =
        survivors.on(
            List.of(
                """
                <mutations partial="true">
                <mutation detected='false' status='SURVIVED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>check</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>42</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.ConditionalsBoundaryMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest/><description>changed conditional boundary</description></mutation>
                <mutation detected='true' status='KILLED' numberOfTestsRun='2'><sourceFile>LinksGate.java</sourceFile><mutatedClass>dev.hodos.check.LinksGate</mutatedClass><mutatedMethod>report</mutatedMethod><methodDescription>()Z</methodDescription><lineNumber>50</lineNumber><mutator>org.pitest.mutationtest.engine.gregor.mutators.ConditionalsBoundaryMutator</mutator><indexes><index>5</index></indexes><blocks><block>0</block></blocks><killingTest>dev.hodos.check.LinksGateTest</killingTest><description>changed conditional boundary</description></mutation>
                </mutations>
                """));

    assertThat(findings)
        .containsExactly(
            "register row dev.hodos.check.LinksGate report ConditionalsBoundaryMutator matches no"
                + " survivor");
  }

  @Test
  void aRegisterRowWithoutReasonIsRefusedNamingIt() {
    assertThatThrownBy(() ->
            new Survivors(
                ChangedLines.of("", List.of()),
                """
                class\tmethod\tmutator\treason
                dev.hodos.check.LinksGate\tcheck\tConditionalsBoundaryMutator\t
                """))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(
            "register row `dev.hodos.check.LinksGate\tcheck\tConditionalsBoundaryMutator\t`"
                + " needs a class, a method, a mutator and a reason");
  }

  @Test
  void aReportThatIsNoXmlIsRefusedNamingItsStart() {
    Survivors survivors =
        new Survivors(ChangedLines.of("", List.of()), "class\tmethod\tmutator\treason\n");

    assertThatThrownBy(() -> survivors.on(List.of("<html>\n<body>")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("mutation report `<html>` is no XML");
  }

  @Test
  void aReportDeclaringDoctypeIsRefusedSoNoEntityIsRead() {
    Survivors survivors =
        new Survivors(ChangedLines.of("", List.of()), "class\tmethod\tmutator\treason\n");

    assertThatThrownBy(() ->
            survivors.on(
                List.of(
                    """
                    <!DOCTYPE mutations [<!ENTITY status "SURVIVED">]>
                    <mutations>&status;</mutations>
                    """)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageStartingWith("mutation report `<!DOCTYPE mutations");
  }
}
