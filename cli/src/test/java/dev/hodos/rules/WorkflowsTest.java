package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WorkflowsTest {

  private final Workflows workflows = new Workflows();

  @Test
  void everyActionIsPinnedToFullCommitShaWithItsVersionComment() {
    assertThat(workflows.steps())
        .isNotEmpty()
        .allSatisfy(step -> {
          assertThat(step.uses()).as(step.where()).matches("[\\w./-]+@[0-9a-f]{40}");
          assertThat(step.comment()).as(step.where()).matches("v\\d+(\\.\\d+)*");
        });
  }

  @Test
  void everyJobHoldsTimeoutMinutes() {
    assertThat(workflows.jobs())
        .isNotEmpty()
        .allSatisfy(job -> assertThat(job.timeoutMinutes()).as(job.where()).isNotBlank());
  }
}
