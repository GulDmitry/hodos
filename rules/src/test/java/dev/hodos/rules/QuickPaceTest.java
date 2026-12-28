package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class QuickPaceTest {

  private final CodeBase codeBase;

  QuickPaceTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void whenQuickIsPassedThenNoPropertyTestNoCoverageAndNoMutantRuns() {
    String conventions = codeBase.text("build-logic/src/main/groovy/hodos.conventions.gradle");
    String root = codeBase.text("build-logic/src/main/groovy/hodos.root.gradle");

    assertThat(conventions)
        .contains("providers.gradleProperty('quick')")
        .contains("excludeEngines 'jqwik'")
        .contains("jacoco { enabled = !quick }")
        .contains(
            "tasks.named('jacocoTestReport') { reports { xml.required = true }; enabled = !quick }")
        .contains("tasks.named('jacocoTestCoverageVerification') { enabled = !quick }");
    assertThat(root)
        .contains("providers.gradleProperty('quick')")
        .contains("def mutants = !quick && !providers.gradleProperty('noMutation').isPresent()")
        .contains("if (mutants) {\n        dependsOn ':build-tools:pitestDiff'")
        .contains("if (mutants && !gradle.startParameter.taskNames.contains('--tests'))");
  }

  @Test
  void whenTheTurboCommitGateIsConfiguredThenItRunsGateWithQuickAndTheEndGateNever() {
    String properties = codeBase.text("harness/loop.properties");

    assertThat(properties)
        .contains("gate.commit.suites.turbo=gate -Pquick\n")
        .contains("gate.end.suites=gate --rerun-tasks\n");
  }
}
