package dev.hodos.core.cache;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FakeSpecTree;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class AskedTreeTest {

  @Test
  void everyPathAskedIsRecordedWithItsAnswer() {
    AskedTree tree =
        new AskedTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Set.of(),
                Map.of(),
                Map.of("README.md", "# hodos\n")));

    boolean page = tree.holds("README.md");
    boolean outside = tree.holds("../outside.md");

    assertThat(page).isTrue();
    assertThat(outside).isFalse();
    assertThat(tree.asked())
        .containsExactly(Map.entry("../outside.md", false), Map.entry("README.md", true));
  }

  @Test
  void everyQuestionButWhetherPathIsHeldIsAnsweredByTheWrappedTree() {
    Comment note = new Comment("draft", new Span("README.md", 3, 3));
    DocumentTree page = new DocumentTree("README.md", Optional.empty(), List.of());
    AskedTree tree =
        new AskedTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Set.of(NodeKind.REQUIREMENT),
                Map.of("README.md", page),
                Map.of("README.md", "# hodos\n"),
                Map.of("README.md", List.of(note))));

    assertThat(tree.kinds()).containsExactly(NodeKind.REQUIREMENT);
    assertThat(tree.document("README.md")).contains(page);
    assertThat(tree.text("README.md")).contains("# hodos\n");
    assertThat(tree.comments("README.md")).containsExactly(note);
    assertThat(tree.asked()).isEmpty();
  }

  @Test
  void whenGatesAskInterleavedThenEveryAskedPathIsKeptInOrder() {
    AskedTree tree =
        new AskedTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()), Set.of(), Map.of(), Map.of()));

    IntStream.range(0, 5000)
        .forEach(n -> {
          tree.holds("b" + String.format("%05d", n));
          tree.holds("a" + String.format("%05d", n));
        });

    assertThat(tree.asked()).hasSize(10_000);
    assertThat(tree.asked().firstKey()).isEqualTo("a00000");
    assertThat(tree.asked().lastKey()).isEqualTo("b04999");
  }

  @Test
  void whenPageIsAskedThenTheKeptRunIsServedOnlyWhileThatPageAnswersTheSame() {
    Graph graph = new Graph(List.of(), List.of(), List.of());
    AskedTree tree =
        new AskedTree(
            new FakeSpecTree(graph, Set.of(), Map.of(), Map.of("README.md", "# hodos\n")));

    SpecPage held = tree.page("README.md");
    SpecPage absent = tree.page("gone.md");

    assertThat(held).isEqualTo(new SpecPage(List.of(), List.of(), List.of()));
    assertThat(absent).isEqualTo(held);
    assertThat(tree.asked())
        .containsExactly(Map.entry("README.md", true), Map.entry("gone.md", false));
    assertThat(tree.pages()).isEmpty();
  }
}
