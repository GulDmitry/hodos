package dev.hodos.cli.compose;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;

final class FakeFailingGate implements Gate {

  @Override
  public String id() {
    return "failing";
  }

  @Override
  public GateResult run(SpecTree tree) {
    throw new IllegalStateException("gate failing broke");
  }
}
