package dev.hodos.core.tree;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class ProseTest {

  @Test
  void linksAreThoseOfPassagesHeadingsItemsAndCellsButNotFencedBlocks() {
    Span line = new Span("a.md", 1, 1);
    Link passage = new Link("p.md", List.of(new Text("p", line)), line);
    Link heading = new Link("h.md", List.of(), line);
    Link item = new Link("i.md", List.of(), line);
    Link cell = new Link("c.md", List.of(), line);

    assertThat(
            Prose.links(
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(List.of(new Text("See ", line), passage), line),
                        new Heading(2, List.of(heading), line),
                        new ListItem(List.of(new Passage(List.of(item), line)), line),
                        new FencedBlock("md", "[f](f.md)", line),
                        new Table(
                            new Row(List.of(new Cell(List.of(cell), line)), line),
                            List.of(),
                            line)))))
        .containsExactly(passage, heading, item, cell);
  }

  @Test
  void textsAreTheWordsOfPassagesLinkLabelsHeadingsAndItemsButNotFencedBlocks() {
    Span line = new Span("a.md", 1, 1);
    Text passage = new Text("See ", line);
    Text heading = new Text("Title", line);
    Text item = new Text("item", line);
    Text label = new Text("p", line);

    assertThat(
            Prose.texts(
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(List.of(passage, new Link("p.md", List.of(label), line)), line),
                        new Heading(2, List.of(heading), line),
                        new ListItem(List.of(new Passage(List.of(item), line)), line),
                        new FencedBlock("md", "code", line)))))
        .containsExactly(passage, label, heading, item);
  }

  @Test
  void blockIsItsWrittenInlinesWithTheLabelOfLinkInPlaceOfTheLink() {
    Span line = new Span("a.md", 1, 1);
    Text label = new Text("here", line);
    Text lead = new Text("See ", line);

    assertThat(Prose.of(new Passage(List.of(lead, new Link("p.md", List.of(label), line)), line)))
        .containsExactly(List.of(lead, label));
  }

  @Test
  void frontMatterAndFencedBlockWriteNoProse() {
    Span line = new Span("a.md", 1, 1);

    assertThat(Prose.of(new FrontMatter(new TreeMap<>(), line))).isEmpty();
    assertThat(Prose.of(new FencedBlock("md", "text", line))).isEmpty();
  }
}
