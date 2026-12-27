package dev.hodos.adapter.java;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.cache.NoCache;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceMentions.SourceMention;
import dev.hodos.core.profile.MentionRule;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class JavaMentionsTest {

  @Test
  void anIdInOneCommentOneTestNameAndAnAnnotationIsFoundWithItsLineAndType() {
    SortedMap<String, String> sources =
        new TreeMap<>(
            Map.of(
                "src/shop/Cart.java",
                """
                package shop;

                // Realizes ABC-1.
                final class Cart {

                  @Tag("ABC-2")
                  void abc_3_totalsTheLines() {}

                  static final class Line {
                    // ABC-4
                  }
                }
                """));
    JavaMentions mentions =
        new JavaMentions(
            () -> sources,
            List.of(
                new MentionRule(
                    "\\b(?P<id>ABC-[0-9]+)\\b", "", EdgeKind.REALIZES, false, List.of()),
                new MentionRule(
                    "\\babc_(?P<id>[0-9]+)_", "requirement", EdgeKind.REALIZES, false, List.of())),
            new DeclaredTypes(new NoCache(), "tool"));

    assertThat(mentions.found())
        .containsExactly(
            new SourceMention("ABC-1", "", new Span("src/shop/Cart.java", 3, 3), "Cart"),
            new SourceMention("ABC-2", "", new Span("src/shop/Cart.java", 6, 6), "Cart"),
            new SourceMention("ABC-4", "", new Span("src/shop/Cart.java", 10, 10), "Line"),
            new SourceMention("3", "requirement", new Span("src/shop/Cart.java", 7, 7), "Cart"));
  }

  @Test
  void idOnTheFirstOrLastLineOfNestedTypeBelongsToItAndIdAboveAllTypesToTheFirstDeclared() {
    SortedMap<String, String> sources =
        new TreeMap<>(
            Map.of(
                "src/shop/Carts.java",
                """
                // ABC-1
                final class Cart {
                  static final class Line { // ABC-2
                    int total;
                  } // ABC-3
                }
                """));
    JavaMentions mentions =
        new JavaMentions(
            () -> sources,
            List.of(
                new MentionRule(
                    "\\b(?P<id>ABC-[0-9]+)\\b", "", EdgeKind.REALIZES, false, List.of())),
            new DeclaredTypes(new NoCache(), "tool"));

    assertThat(mentions.found())
        .containsExactly(
            new SourceMention("ABC-1", "", new Span("src/shop/Carts.java", 1, 1), "Cart"),
            new SourceMention("ABC-2", "", new Span("src/shop/Carts.java", 3, 3), "Line"),
            new SourceMention("ABC-3", "", new Span("src/shop/Carts.java", 5, 5), "Line"));
  }

  @Test
  void idInFileWithNoTypeBelongsToTheFileNameWithoutItsFolderAndExtension() {
    SortedMap<String, String> sources =
        new TreeMap<>(Map.of("src/shop/package-info.java", "// ABC-1\npackage shop;\n"));
    JavaMentions mentions =
        new JavaMentions(
            () -> sources,
            List.of(
                new MentionRule(
                    "\\b(?P<id>ABC-[0-9]+)\\b", "", EdgeKind.REALIZES, false, List.of())),
            new DeclaredTypes(new NoCache(), "tool"));

    assertThat(mentions.found())
        .containsExactly(
            new SourceMention(
                "ABC-1", "", new Span("src/shop/package-info.java", 1, 1), "package-info"));
  }
}
