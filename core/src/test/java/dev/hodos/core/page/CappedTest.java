package dev.hodos.core.page;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class CappedTest {

  @Test
  void resultOfExactlyTheCapIsWholeWithNoContinuation() {
    String result = "x".repeat(39) + "\n";

    assertThat(new Capped(10).part(result, new Continuation("search", List.of("x"), 0, "ab")))
        .isEqualTo(result);
  }

  @Test
  void cutInsideLineNeverSplitsSurrogatePair() {
    String result = "a" + "😀".repeat(63) + "b".repeat(80);

    String part = new Capped(40).part(result, new Continuation("open", List.of("x"), 0, "ab"));

    assertThat(part.indexOf("\ncontinuation")).isEqualTo(125);
  }

  @Test
  void partWhoseOnlyLineIsTheContinuationIsCut() {
    assertThat(Capped.cut("\ncontinuation: ab\n")).isTrue();
  }

  @Test
  void partOfLongAnswerHoldsNoMoreThanTheCapWithItsContinuationLine() {
    String part =
        new Capped(40).part("x".repeat(500), new Continuation("open", List.of("x"), 0, "ab"));

    assertThat(part).hasSize(160).endsWith("\n");
    assertThat(Capped.cut(part)).isTrue();
  }
}
