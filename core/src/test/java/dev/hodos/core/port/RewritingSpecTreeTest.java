package dev.hodos.core.port;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RewritingSpecTreeTest {

  @Test
  void whenATreeRewritesTheGraphThenItsPagesAndEachPageComeFromTheRewrittenGraph() {
    Node first =
        new Node(
            new CanonicalId("a#requirement:x"),
            NodeKind.REQUIREMENT,
            "spec",
            new Span("a.md", 1, 2));
    Node added =
        new Node(
            new CanonicalId("code#symbol:y"),
            NodeKind.CODE_SYMBOL,
            "code",
            new Span("b.src", 1, 2));
    SpecTree wrapped =
        new FakeTree(
            new GraphBuilder().add(new Fragment(List.of(first), List.of(), List.of())).build());

    SpecTree rewriting =
        new FakeRewriting(
            wrapped,
            new GraphBuilder()
                .add(new Fragment(List.of(first, added), List.of(), List.of()))
                .build());

    assertThat(wrapped.pages()).containsExactly("a.md");
    assertThat(rewriting.pages()).containsExactly("a.md", "b.src");
    assertThat(rewriting.page("b.src").nodes()).containsExactly(added);
    assertThat(wrapped.page("b.src").nodes()).isEmpty();
  }

  private record FakeTree(Graph graph) implements SpecTree {

    @Override
    public boolean holds(String path) {
      return true;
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

  private static final class FakeRewriting extends RewritingSpecTree {

    private final Graph changed;

    FakeRewriting(SpecTree tree, Graph changed) {
      super(tree);
      this.changed = changed;
    }

    @Override
    protected Graph rewritten() {
      return changed;
    }
  }
}
