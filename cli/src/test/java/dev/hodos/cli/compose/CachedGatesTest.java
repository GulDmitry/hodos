package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.cache.NoCache;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CachedGatesTest {

  @TempDir private Path root;

  @Test
  void whenGatesRunAtOnceThenTheResultsAreInGateOrderAndEqualTheSerialRun() throws IOException {
    SpecTree tree =
        new ConfigurationAssembly()
            .tree(
                root,
                new ConfigurationAssembly()
                    .reader(root, new ConfigurationAssembly().configuration(root)));
    CountDownLatch together = new CountDownLatch(2);
    List<Gate> gates =
        List.of(
            new FakeGate("one", together),
            new FakeGate("two", together),
            new FakeGate("three", new CountDownLatch(0)));

    List<GateResult> results = new CachedGates(new NoCache(), "key").run(gates, tree, false);

    assertThat(results)
        .containsExactly(
            GateResult.of(List.of(new Finding("one", "a.md", 1, "found"))),
            GateResult.of(List.of(new Finding("two", "a.md", 1, "found"))),
            GateResult.of(List.of(new Finding("three", "a.md", 1, "found"))));
  }

  @Test
  void whenOneGateFailsThenTheRunFailsWithThatGatesError() {
    SpecTree tree =
        new ConfigurationAssembly()
            .tree(
                root,
                new ConfigurationAssembly()
                    .reader(root, new ConfigurationAssembly().configuration(root)));
    Gate failing = new FakeFailingGate();

    assertThatThrownBy(() ->
            new CachedGates(new NoCache(), "key")
                .run(List.of(failing, new FakeGate("fine", new CountDownLatch(0))), tree, false))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("gate failing broke");
  }

  private record FakeGate(String id, CountDownLatch together) implements Gate {

    @Override
    public GateResult run(SpecTree tree) {
      together.countDown();
      long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
      while (together.getCount() > 0 && System.nanoTime() < deadline) {
        Thread.onSpinWait();
      }
      if (together.getCount() > 0) {
        throw new IllegalStateException("gate " + id + " ran alone");
      }
      return GateResult.of(List.of(new Finding(id, "a.md", 1, "found")));
    }
  }
}
