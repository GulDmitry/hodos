package dev.hodos.advise;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

final class TestSplitAdviceBuilder {

  private final String text;

  TestSplitAdviceBuilder(String text) {
    this.text = text;
  }

  List<Recommendation> build() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("a.md", "R1", NodeKind.REQUIREMENT, 1, (int) text.lines().count());
    return new SplitSubjectsRecommender()
        .recommend(
            new FakeSpecTree(graph.build(), Map.of(), new TreeMap<>(), Map.of("a.md", text)),
            List.of());
  }
}
