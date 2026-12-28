package dev.hodos.core.gate;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.List;

record FakePageGate() implements PageGate {

  @Override
  public String id() {
    return "one";
  }

  @Override
  public GateResult run(SpecTree tree, String path) {
    return new GateResult(
        List.of(new Finding("one", path, 1, "seen")), List.of("tree-level notice"));
  }
}
