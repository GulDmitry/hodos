package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.cache.NoCache;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GateRunTest {

  @Test
  void whenPageGateRunsOverThreePagesThenEachPageIsGivenOnceInPathOrder() {
    List<String> given = new ArrayList<>();
    PageGate gate = new FakePageGate(given);

    List<GateResult> results =
        new CachedGates(new NoCache(), "key")
            .run(List.of(gate), new FakePagedTree(List.of("a.md", "b.md", "c.md")), false);

    assertThat(given).containsExactly("a.md", "b.md", "c.md");
    assertThat(results)
        .containsExactly(
            GateResult.of(
                List.of(
                    new Finding("paged", "a.md", 1, "read"),
                    new Finding("paged", "b.md", 1, "read"),
                    new Finding("paged", "c.md", 1, "read"))));
  }

  private record FakePageGate(List<String> given) implements PageGate {

    @Override
    public String id() {
      return "paged";
    }

    @Override
    public GateResult run(SpecTree tree, String path) {
      given.add(path);
      return GateResult.of(List.of(new Finding("paged", path, 1, "read")));
    }
  }

  private record FakePagedTree(List<String> pages) implements SpecTree {

    @Override
    public Graph graph() {
      return new Graph(List.of(), List.of(), List.of());
    }

    @Override
    public boolean holds(String path) {
      return pages.contains(path);
    }

    @Override
    public Set<NodeKind> kinds() {
      return Set.of();
    }

    @Override
    public Optional<DocumentTree> document(String path) {
      return Optional.empty();
    }

    @Override
    public Optional<String> text(String path) {
      return Optional.empty();
    }
  }
}
