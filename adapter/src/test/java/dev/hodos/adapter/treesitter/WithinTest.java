package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class WithinTest {

  @Test
  void ofTwoSpansHoldingTheOneInsideTheNarrowerIsChosenWhereverItLies() {
    Span wide = new Span("A.java", 1, 20);
    Span narrow = new Span("A.java", 15, 16);

    assertThat(
            Within.innermost(
                List.of(wide, narrow), Function.identity(), new Span("A.java", 15, 15)))
        .contains(narrow);
  }
}
