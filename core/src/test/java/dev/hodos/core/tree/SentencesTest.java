package dev.hodos.core.tree;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Sentences.Sentence;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SentencesTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "Eight words stand here. Then it runs on. | Eight words stand here. | Then it runs on.",
        "E.g. tools i.e. one, etc. and cf. two vs. three. Next one. | E.g. tools i.e. one, etc. and"
            + " cf. two vs. three. | Next one.",
        "One two (five six.) Seven eight. | One two (five six.) | Seven eight.",
        "One 'two three.' Four five! | One 'two three.' | Four five!",
        "Start one · start two | Start one | · start two",
        "One two\u2028three four | One two | three four",
        "Why? Because. | Why? | Because."
      })
  void proseDividesAtStopsSeparatorsLineEndsAndFieldKeysButNotAtAbbreviations(
      String text, String first, String second) {
    List<Sentence> sentences = Sentences.of(List.of(new Text(text, new Span("a.md", 4, 4))));

    assertThat(sentences).containsExactly(new Sentence(first, 4), new Sentence(second, 4));
  }

  @Test
  void codeSpanKeepsItsStopAndSpacesInsideOneSentenceAndLinkTextIsDropped() {
    List<Sentence> sentences =
        Sentences.of(
            List.of(
                new Text("Call ", new Span("a.md", 2, 2)),
                new Code("x. y", new Span("a.md", 2, 2)),
                new Text(" now. Then ", new Span("a.md", 2, 2)),
                new Link("b.md", List.of(), new Span("a.md", 3, 3)),
                new Text("go on.", new Span("a.md", 3, 3))));

    assertThat(sentences)
        .containsExactly(new Sentence("Call x.\u00a0y now.", 2), new Sentence("Then go on.", 2));
  }

  @Test
  void paragraphOpeningWithFieldKeyDividesAtEachLineOpeningWithKey() {
    List<Sentence> sentences =
        Sentences.of(
            List.of(
                new Text(
                    "Kind: unit tests. And more\nHolds: the one list", new Span("a.md", 4, 4))));

    assertThat(sentences)
        .containsExactly(
            new Sentence("Kind: unit tests.", 4),
            new Sentence("And more", 4),
            new Sentence("Holds: the one list", 4));
  }

  @Test
  void sentenceOpeningOnLaterLineIsGivenThatLine() {
    List<Sentence> sentences =
        Sentences.of(
            List.of(
                new Text("One stop. ", new Span("a.md", 2, 2)),
                new Text("Two stop.", new Span("a.md", 3, 3))));

    assertThat(sentences).extracting(Sentence::line).containsExactly(2, 3);
  }

  @Test
  void wordsAreTheTokensHoldingLetterOrDigit() {
    assertThat(new Sentence("A — 12 words, here.", 1).words())
        .containsExactly("A", "12", "words,", "here.");
  }
}
