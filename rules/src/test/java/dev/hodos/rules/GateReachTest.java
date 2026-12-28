package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GateReachTest {

  private final TaskGraph graph = new TaskGraph(System.getProperty("hodos.edges"));
  private final Set<String> reached = graph.reached(":gate");
  private final List<String> modules = List.of(System.getProperty("hodos.modules").split(";", -1));

  @Test
  void everyVerificationTaskOfEveryProjectIsReachedFromGate() {
    assertThat(System.getProperty("hodos.verification").split(";", -1))
        .filteredOn(task -> !reached.contains(task))
        .as(
            "left out on purpose: pitest mutates whole modules nightly (nightly.yml);"
                + " spotlessApply rewrites the layout and checks nothing, spotlessCheck checks it;"
                + " spotlessDiagnose prints what spotlessCheck refuses;"
                + " mentionBudget measures a wall time, and a gate is deterministic;"
                + " testsFor prints the tests of the working tree's change and checks nothing;"
                + " mutationScore prints the score of whole-module pitest runs, which are nightly;"
                + " pitestDiff runs in CI's own mutation job,"
                + " and the gate there runs with -PnoMutation;"
                + " the native tasks need GraalVM's native-image, which the gate does not")
        .allMatch(task ->
            task.matches(
                ".*:(pitest(Diff)?|mentionBudget|testsFor|mutationScore"
                    + "|native(SmokeTest|Test|TestBuild)|spotless(Java)?(Apply|Diagnose))"));
  }

  @Test
  void moduleTestRunsNoCheckstylePmdOrJacocoTask() {
    Set<String> linted = Set.of(System.getProperty("hodos.linted").split(";", -1));

    assertThat(linted)
        .contains(
            ":core:checkstyleTest",
            ":core:pmdMain",
            ":core:jacocoTestReport",
            ":core:jacocoTestCoverageVerification");
    assertThat(graph.reachedFromEach(modules, "test"))
        .contains(":core:test", ":cli:test")
        .noneMatch(linted::contains);
  }

  @Test
  void checkAndGateRunEveryCheckstylePmdAndJacocoTask() {
    String[] linted = System.getProperty("hodos.linted").split(";", -1);

    assertThat(graph.reachedFromEach(modules, "check")).contains(linted);
    assertThat(reached).contains(linted);
  }

  @Test
  void coverageVerificationRunsAfterItsReportAndItsTests() {
    assertThat(System.getProperty("hodos.after").split(";", -1))
        .contains(
            ":core:jacocoTestCoverageVerification<:core:jacocoTestReport,:core:test",
            ":core:jacocoTestReport<:core:test")
        .allMatch(entry ->
            entry.matches("(:[\\w-]+):jacocoTestReport<\\1:test")
                || entry.matches(
                    "(:[\\w-]+):jacocoTestCoverageVerification<\\1:jacocoTestReport,\\1:test"));
  }

  @Test
  void gateReachesNoTaskThatCallsModel() {
    assertThat(System.getProperty("hodos.modelled").split(";", -1))
        .contains(":cli:stand")
        .noneMatch(reached::contains);
  }

  @Test
  void gateReachesNeitherTheStandScoreNorTheStandComparison() {
    assertThat(reached).doesNotContain(":cli:standScore", ":cli:standCompare");
  }
}
