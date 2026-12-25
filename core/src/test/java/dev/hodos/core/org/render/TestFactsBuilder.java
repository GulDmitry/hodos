package dev.hodos.core.org.render;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.stream.IntStream;

final class TestFactsBuilder {

  List<Fact> facts(String aggregate, int count) {
    return IntStream.range(0, count)
        .mapToObj(at ->
            new Fact(
                "#operation:" + aggregate + at,
                NodeKind.OPERATION,
                aggregate + at,
                "a/B.java",
                "",
                aggregate))
        .toList();
  }
}
