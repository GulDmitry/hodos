package dev.hodos.adapter.java;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JavaSymbolsTest {

  @TempDir private Path root;

  @Test
  void typeOfSourceRootIsDeclaredAndOneOutsideEveryRootIsNot() throws IOException {
    Files.createDirectories(root.resolve("core/src/main/java/demo"));
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(
        root.resolve("core/src/main/java/demo/Gate.java"),
        """
        package demo;

        public interface Gate {
          record Result(int n) {}

          enum Kind { LINK }
        }
        """);
    Files.writeString(root.resolve("docs/Old.java"), "final class OldGate {}\n");
    Files.writeString(root.resolve("core/src/main/java/demo/notes.md"), "final class Ghost {}\n");
    JavaSymbols symbols = new JavaSymbols(root, List.of("core/src/main/java", "nav/src/main/java"));

    assertThat(List.of("Gate", "Result", "Kind", "OldGate", "Ghost"))
        .map(symbols::declares)
        .containsExactly(true, true, true, false, false);
  }

  @ParameterizedTest
  @CsvSource({
    "LinksGate, true",
    "Gate, true",
    "hodos check links, false",
    "docs/README.md, false",
    "Main.java, false",
    "R99, false",
    "README, false"
  })
  void wordIsSymbolOnlyWhenItStartsUpperCaseAndHoldsLowerCaseLetter(String word, boolean symbol) {
    assertThat(new JavaSymbols(root, List.of()).isSymbol(word)).isEqualTo(symbol);
  }

  @Test
  void globMatchingFileMatchesAndOneMatchingNoneOrOnlyIgnoredFilesDoesNot() throws IOException {
    Files.createDirectories(root.resolve("check/src"));
    Files.writeString(root.resolve("check/src/Gate.java"), "");
    Files.writeString(root.resolve("notes.md"), "");
    Files.createDirectories(root.resolve(".git"));
    Files.createDirectories(root.resolve("nav/build"));
    Files.writeString(root.resolve(".gitignore"), "build/\n");
    Files.writeString(root.resolve("nav/build/Old.class"), "");
    JavaSymbols symbols = new JavaSymbols(root, List.of());

    assertThat(List.of("check/src/**", "**/notes.md", "gone/**", "nav/**"))
        .map(symbols::matches)
        .containsExactly(true, true, false, false);
  }
}
