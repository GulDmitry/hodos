package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WordsTest {

  @Test
  void textIsLowerCasedAndSplitOnWhatIsNoLetterOrDigit() {
    assertThat(Words.of("  `SpecTree`, Ränge-7 ok"))
        .containsExactly("spectree", "ränge", "7", "ok");
  }
}
