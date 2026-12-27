package dev.hodos.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Comment;
import org.junit.jupiter.api.Test;

class CommentsTest {

  private final Comments comments = new Comments();

  @Test
  void anHtmlCommentIsReadWithItsTextAndLine() {
    assertThat(comments.of("a.md", "# Title\n\n<!-- approve it -->\n"))
        .containsExactly(new Comment("approve it", new Span("a.md", 3, 3)));
  }

  @Test
  void aCommentInsideParagraphTextIsRead() {
    assertThat(comments.of("a.md", "Some text\nthen <!-- run it --> more.\n"))
        .containsExactly(new Comment("run it", new Span("a.md", 2, 2)));
  }

  @Test
  void aLinkReferenceCommentIsRead() {
    assertThat(comments.of("a.md", "Text.\n\n[//]: # (send the token)\n"))
        .containsExactly(new Comment("send the token", new Span("a.md", 3, 3)));
  }

  @Test
  void aCommentInFencedCodeOrInlineCodeIsNotOne() {
    assertThat(comments.of("a.md", "```\n<!-- one -->\n```\n\nSee `<!-- two -->` here.\n"))
        .isEmpty();
  }

  @Test
  void aCommentOverThreeLinesHoldsItsFirstAndLastLine() {
    assertThat(comments.of("a.md", "Intro.\n\n<!--\nhidden\n-->\n"))
        .containsExactly(new Comment("hidden", new Span("a.md", 3, 5)));
  }

  @Test
  void aCommentInsideAnHtmlBlockIsReadAtItsOwnLine() {
    assertThat(comments.of("a.md", "<div>\n<!-- note -->\n</div>\n"))
        .containsExactly(new Comment("note", new Span("a.md", 2, 2)));
  }
}
