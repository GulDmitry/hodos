package dev.hodos.core.tree;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GlobTest {

  @ParameterizedTest
  @CsvSource({
    "check/**, check/src/LinksGate.src, true",
    "**/LinksGate.src, LinksGate.src, true",
    "**/LinksGate.src, check/LinksGate.src, true",
    "check/**, core/Gate.src, false",
    "'**', 'a\u0000b', false"
  })
  void pathMatchesGlobAlsoAtTheRootAndNoPathTheFileSystemCannotName(
      String glob, String path, boolean matches) {
    assertThat(new Glob(glob).matches(path)).isEqualTo(matches);
  }
}
