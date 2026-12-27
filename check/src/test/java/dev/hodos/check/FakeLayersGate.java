package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;
import java.util.List;

final class FakeLayersGate implements Gate {

  @Override
  public String id() {
    return "layers";
  }

  @Override
  public GateResult run(SpecTree tree) {
    return new GateResult(
        List.of(new Finding("layers", "a.md", 1, "soft"), new Finding("layers", "b.md", 2, "hard")),
        List.of("a notice"));
  }
}
