package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class HybridTest {

  @Test
  void nodeRankedHighByBothRankingsRanksFirst() {
    List<String> fused = Hybrid.fused(List.of("x", "y", "z"), List.of("y", "z", "x"));

    assertThat(fused).containsExactly("y", "x", "z");
  }

  @Test
  void nodeInBothRankingsAtSixtyOutranksNodeFirstInOneOnly() {
    List<String> lexical = new ArrayList<>(List.of("a"));
    lexical.addAll(Collections.nCopies(59, "q"));
    lexical.add("b");
    List<String> dense = new ArrayList<>(Collections.nCopies(60, "p"));
    dense.add("b");

    List<String> fused = Hybrid.fused(lexical, dense);

    assertThat(fused).containsSubsequence("b", "a");
  }
}
