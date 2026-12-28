package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.ToolCall;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PagesTest {

  @Test
  void grepListsEveryLineHoldingTheTextWhateverItsCaseWithItsPathAndLine() {
    Pages pages = new Pages(new TestCorpusBuilder().corpus(Optional.empty(), 8000));

    Optional<ToolAnswer> answer =
        pages.raw(new ToolCall("c1", "grep", Map.of("text", "shall NAME")));

    assertThat(answer)
        .contains(
            new ToolAnswer(
                """
                specs/check/spec.md:6: A link SHALL name a file the tree holds.
                specs/check/spec.md:9: An anchor SHALL name a heading of its file.
                """,
                Optional.empty(),
                List.of(),
                Optional.empty()));
  }

  @Test
  void readOfFileInTheTreePrintsItAndOpensEveryNodeItHolds() {
    Corpus corpus =
        new TestCorpusBuilder().page("specs/README.md", "# Specs\n").corpus(Optional.empty(), 8000);

    Optional<ToolAnswer> answer =
        new Pages(corpus).raw(new ToolCall("c1", "read", Map.of("path", "specs/check/spec.md")));

    assertThat(answer)
        .contains(
            new ToolAnswer(
                corpus.tree().text("specs/check/spec.md").orElseThrow(),
                Optional.empty(),
                List.of(
                    "check#requirement:anchors-resolve",
                    "check#requirement:links-resolve",
                    "specs/check/spec.md"),
                Optional.of("specs/check/spec.md")));
  }

  @Test
  void linkOfAnOpenedPageIsFollowedByItsResolvedPathWithAnAnchor() {
    Pages pages =
        new Pages(
            new TestCorpusBuilder()
                .page("specs/README.md", "# Specs\n\n[check](check/spec.md)\n")
                .link("specs/README.md", "check/spec.md", "specs/check/spec.md")
                .corpus(Optional.of("specs/README.md"), 8000));

    Optional<ToolAnswer> answer =
        pages.linked(
            new ToolCall("c1", "open", Map.of("link", "specs/check/spec.md#links")),
            Set.of("specs/README.md"));

    assertThat(answer.flatMap(ToolAnswer::page)).contains("specs/check/spec.md");
  }

  @Test
  void linkOnlyAnUnopenedPageHoldsIsRefusedThoughTheOpenedPageLinksAnother() {
    Pages pages =
        new Pages(
            new TestCorpusBuilder()
                .page("specs/README.md", "# Specs\n\n[check](check/spec.md)\n")
                .page("specs/glossary.md", "# Glossary\n")
                .link("specs/README.md", "check/spec.md", "specs/check/spec.md")
                .link("specs/check/spec.md", "../glossary.md", "specs/glossary.md")
                .corpus(Optional.of("specs/README.md"), 8000));

    Optional<ToolAnswer> answer =
        pages.linked(
            new ToolCall("c1", "open", Map.of("link", "../glossary.md")),
            Set.of("specs/README.md"));

    assertThat(answer).contains(ToolAnswer.refused("no page you have read links `../glossary.md`"));
  }

  @Test
  void filesOfTheTreeAreItsPagesAndNoCodeFile() {
    Pages pages =
        new Pages(
            new TestCorpusBuilder()
                .leaf(NodeKind.CODE_SYMBOL, "src/Links.java#Links", "src/Links.java")
                .corpus(Optional.empty(), 8000));

    assertThat(pages.documents()).containsExactly("specs/check/spec.md");
  }
}
