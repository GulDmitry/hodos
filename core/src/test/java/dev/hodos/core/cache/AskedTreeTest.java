package dev.hodos.core.cache;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FakeSpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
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
  void whenTwoGatesAskAtOnceThenEveryAskedPathIsKept() throws Exception {
    AskedTree tree =
        new AskedTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()), Set.of(), Map.of(), Map.of()));
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService pool = Executors.newFixedThreadPool(2);
    try {
      List<Future<?>> asks =
          List.of("a", "b").stream()
              .map(prefix ->
                  pool.submit(() -> {
                    start.await();
                    IntStream.range(0, 5000)
                        .forEach(n -> tree.holds(prefix + String.format("%05d", n)));
                    return null;
                  }))
              .collect(Collectors.toList());
      start.countDown();
      for (Future<?> ask : asks) {
        ask.get();
      }
    } finally {
      pool.shutdown();
    }

    assertThat(tree.asked()).hasSize(10000);
    assertThat(tree.asked().firstKey()).isEqualTo("a00000");
    assertThat(tree.asked().lastKey()).isEqualTo("b04999");
  }
}
