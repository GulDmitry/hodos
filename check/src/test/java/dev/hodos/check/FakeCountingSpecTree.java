package dev.hodos.check;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

final class FakeCountingSpecTree extends ForwardingSpecTree {

  private final AtomicInteger reads;
  private final AtomicInteger graphs;

  FakeCountingSpecTree(SpecTree held, AtomicInteger reads, AtomicInteger graphs) {
    super(held);
    this.reads = reads;
    this.graphs = graphs;
  }

  @Override
  public Optional<String> text(String path) {
    reads.incrementAndGet();
    return super.text(path);
  }

  @Override
  public Graph graph() {
    graphs.incrementAndGet();
    return super.graph();
  }
}
