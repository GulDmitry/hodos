package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class GateReachTest {

  @Test
  void everyVerificationTaskOfEveryProjectIsReachedFromGate() {
    Set<String> reached = Set.of(System.getProperty("hodos.gate").split(";", -1));

    assertThat(System.getProperty("hodos.verification").split(";", -1))
        .filteredOn(task -> !reached.contains(task))
        .as(
            "left out on purpose: pitest mutates whole modules nightly (nightly.yml);"
                + " spotlessApply rewrites the layout and checks nothing, spotlessCheck checks it;"
                + " spotlessDiagnose prints what spotlessCheck refuses;"
                + " mentionBudget measures a wall time, and a gate is deterministic;"
                + " the native tasks need GraalVM's native-image, which the gate does not")
        .allMatch(task ->
            task.matches(
                ".*:(pitest|mentionBudget|native(SmokeTest|Test|TestBuild)"
                    + "|spotless(Java)?(Apply|Diagnose))"));
  }

  @Test
  void gateReachesNoTaskThatCallsModel() {
    Set<String> reached = Set.of(System.getProperty("hodos.gate").split(";", -1));

    assertThat(System.getProperty("hodos.modelled").split(";", -1))
        .contains(":cli:stand")
        .noneMatch(reached::contains);
  }
}
