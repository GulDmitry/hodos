package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TaskTextTest {

  @Test
  void blankFirstPassageGivesWayToTheFirstPassageHoldingText() {
    Span span = new Span("proposal.md", 1, 1);
    DocumentTree proposal =
        new DocumentTree(
            "proposal.md",
            Optional.empty(),
            List.of(
                new Passage(List.of(new Text(" ", span)), span),
                new Passage(List.of(new Text("A reader stops.", span)), span)));

    assertThat(TaskText.of(proposal, List.of())).contains("A reader stops.");
  }

  @Test
  void sentenceHoldingOnlyTouchedTitleGivesNoTask() {
    Span span = new Span("proposal.md", 1, 1);
    DocumentTree proposal =
        new DocumentTree(
            "proposal.md",
            Optional.empty(),
            List.of(new Passage(List.of(new Text("Links resolve", span)), span)));

    assertThat(TaskText.of(proposal, List.of("Links resolve"))).isEmpty();
  }
}
