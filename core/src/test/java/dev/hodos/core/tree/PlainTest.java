package dev.hodos.core.tree;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlainTest {

  @Test
  void rowReadsCodeAsWrittenAndLinkByItsTextWithCellsJoinedByBars() {
    Span line = new Span("a.md", 3, 3);

    assertThat(
            Plain.text(
                new Row(
                    List.of(
                        new Cell(
                            List.of(new Text(" Run ", line), new Code("hodos check", line)), line),
                        new Cell(
                            List.of(new Link("b.md", List.of(new Text("the rule", line)), line)),
                            line)),
                    line)))
        .isEqualTo("Run hodos check | the rule");
  }

  @Test
  void lineEndedByBreakReadsAsSpace() {
    Span line = new Span("a.md", 3, 3);

    assertThat(
            Plain.text(
                List.of(
                    new Text("five", line), new Text(Text.LINE_END, line), new Text("six", line))))
        .isEqualTo("five six");
  }
}
