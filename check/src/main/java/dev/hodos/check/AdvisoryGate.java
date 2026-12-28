package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;
import java.util.function.Predicate;

/** A gate not set gating: the findings its predicate picks are advisory, the others stay. */
public final class AdvisoryGate implements Gate {

  private final Gate gate;
  private final Predicate<Finding> advisory;

  public AdvisoryGate(Gate gate, Predicate<Finding> advisory) {
    this.gate = gate;
    this.advisory = advisory;
  }

  @Override
  public String id() {
    return gate.id();
  }

  public Gate wrapped() {
    return gate;
  }

  @Override
  public GateResult run(SpecTree tree) {
    GateResult result = gate.run(tree);
    return new GateResult(
        result.findings().stream()
            .map(finding -> advisory.test(finding) ? finding.asAdvisory() : finding)
            .toList(),
        result.notices());
  }
}
