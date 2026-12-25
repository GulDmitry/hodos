package dev.hodos.adapter.java;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.cache.NoCache;
import dev.hodos.core.graph.Span;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JavaSymbolsTest {

  @TempDir private Path root;

  @Test
  void typeOfSourceRootIsDeclaredAtItsLinesAndOneOutsideEveryRootIsNot() throws IOException {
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
    JavaSymbols symbols =
        new JavaSymbols(
            root,
            List.of("core/src/main/java", "nav/src/main/java"),
            new DeclaredTypes(new NoCache(), "development"));

    assertThat(List.of("Gate", "Result", "Kind", "OldGate", "Ghost"))
        .map(symbols::declaration)
        .containsExactly(
            Optional.of(new Span("core/src/main/java/demo/Gate.java", 3, 7)),
            Optional.of(new Span("core/src/main/java/demo/Gate.java", 4, 4)),
            Optional.of(new Span("core/src/main/java/demo/Gate.java", 6, 6)),
            Optional.empty(),
            Optional.empty());
  }

  @Test
  void aSymbolsTextIsItsDeclaration() throws IOException {
    Files.createDirectories(root.resolve("src/demo"));
    Files.writeString(
        root.resolve("src/demo/Gate.java"),
        """
        package demo;

        public interface Gate {
          record Result(int n) {}
        }
        """);
    JavaSymbols symbols =
        new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development"));

    assertThat(List.of("Result", "Ghost"))
        .map(symbols::text)
        .containsExactly(Optional.of("  record Result(int n) {}"), Optional.empty());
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
    assertThat(
            new JavaSymbols(root, List.of(), new DeclaredTypes(new NoCache(), "development"))
                .isSymbol(word))
        .isEqualTo(symbol);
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
    JavaSymbols symbols =
        new JavaSymbols(root, List.of(), new DeclaredTypes(new NoCache(), "development"));

    assertThat(List.of("check/src/**", "**/notes.md", "gone/**", "nav/**"))
        .map(symbols::matches)
        .containsExactly(true, true, false, false);
  }

  @Test
  void sourceRootExistsOnlyWhenConfiguredRootIsFolder() throws IOException {
    Files.createDirectories(root.resolve("src/main/java"));
    Files.writeString(root.resolve("lib"), "a file, not a folder");

    assertThat(
            new JavaSymbols(
                    root, List.of("lib", "gone"), new DeclaredTypes(new NoCache(), "development"))
                .hasSourceRoot())
        .isFalse();
    assertThat(
            new JavaSymbols(
                    root,
                    List.of("gone", "src/main/java"),
                    new DeclaredTypes(new NoCache(), "development"))
                .hasSourceRoot())
        .isTrue();
  }

  @Test
  void textsHoldEachJavaFileOfTheSourceRootsByItsPath() throws IOException {
    Files.createDirectories(root.resolve("src/main/java/demo"));
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(root.resolve("src/main/java/demo/Gate.java"), "interface Gate {}\n");
    Files.writeString(root.resolve("src/main/java/demo/notes.md"), "notes\n");
    Files.writeString(root.resolve("docs/Old.java"), "class Old {}\n");

    assertThat(
            new JavaSymbols(
                    root,
                    List.of("src/main/java", "nav/src"),
                    new DeclaredTypes(new NoCache(), "development"))
                .texts())
        .containsExactly(Map.entry("src/main/java/demo/Gate.java", "interface Gate {}\n"));
  }

  @Test
  void sourceFileEditedAfterTheRunReadItIsDeclaredAndHeldAsItWasThen() throws IOException {
    Path file = root.resolve("src/main/java/Orders.java");
    Files.createDirectories(file.getParent());
    Files.writeString(file, "class Orders {}\n");
    JavaSymbols symbols =
        new JavaSymbols(
            root, List.of("src/main/java"), new DeclaredTypes(new NoCache(), "development"));
    symbols.texts();

    Files.writeString(file, "class Billing {}\n");

    assertThat(symbols.texts())
        .containsExactly(Map.entry("src/main/java/Orders.java", "class Orders {}\n"));
    assertThat(symbols.declaration("Billing")).isEmpty();
  }
}
