package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AdvisoryGateTest {

  @Test
  void whenGateIsNotSetGatingThenEveryMatchingFindingIsAdvisoryAndTheOthersStay() {
    Gate inner = new FakeLayersGate();

    GateResult result =
        new AdvisoryGate(inner, finding -> finding.message().equals("soft"))
            .run(new FakeSpecTree(new TestGraphBuilder().build(), Set.of()));

    assertThat(result.findings())
        .extracting(Finding::message, Finding::advisory)
        .containsExactly(tuple("soft", true), tuple("hard", false));
    assertThat(result.notices()).containsExactly("a notice");
  }
}
