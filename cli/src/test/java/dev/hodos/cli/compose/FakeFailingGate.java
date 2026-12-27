package dev.hodos.cli.compose;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

record FakeFailingGate(CountDownLatch together) implements Gate {

  @Override
  public String id() {
    return "failing";
  }

  @Override
  public GateResult run(SpecTree tree) {
    together.countDown();
    try {
      if (!together.await(5, TimeUnit.SECONDS)) {
        throw new IllegalStateException("gate failing ran alone");
      }
    } catch (InterruptedException interrupted) {
      throw new IllegalStateException(interrupted);
    }
    throw new IllegalStateException("gate failing broke");
  }
}
