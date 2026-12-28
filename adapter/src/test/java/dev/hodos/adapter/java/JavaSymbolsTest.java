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
import org.junit.jupiter.api.Nested;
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
  void aTypesTextIsItsSignatureAndMembersWithoutCommentsAndAnUnknownTypeHasNone()
      throws IOException {
    Files.createDirectories(root.resolve("src/demo"));
    Files.writeString(
        root.resolve("src/demo/Gate.java"),
        """
        package demo;

        public interface Gate {
          /** The count. */
          record Result(int n) {
            int twice() { return n * 2; } // doubled
          }
        }
        """);
    JavaSymbols symbols =
        new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development"));

    assertThat(List.of("Result", "Ghost"))
        .map(symbols::text)
        .containsExactly(
            Optional.of("record Result(int n) {\n}\nint twice() {\n    return n * 2;\n}"),
            Optional.empty());
  }

  @Test
  void whenOneTypeOnlyGainsCommentsIsWrappedAnewAndReordersItsMembersThenItsTextStandsStill()
      throws IOException {
    Files.createDirectories(root.resolve("was/demo"));
    Files.createDirectories(root.resolve("is/demo"));
    Files.writeString(
        root.resolve("was/demo/Ledger.java"),
        """
        package demo;

        final class Ledger {
          private int total;

          int post(int cents) { total += cents; return total; }

          int refund(int cents) { total -= cents; return total; }
        }
        """);
    Files.writeString(
        root.resolve("is/demo/Ledger.java"),
        """
        package demo;

        /** Books what was paid. */
        final class Ledger {

          // Reverses a payment.
          int refund(int cents) {
            total -= cents;
            return total;
          }

          private int total;

          int post(int cents) {
            total += cents; // books it
            return total;
          }
        }
        """);

    assertThat(
            new JavaSymbols(root, List.of("is"), new DeclaredTypes(new NoCache(), "development"))
                .text("Ledger"))
        .isPresent()
        .isEqualTo(
            new JavaSymbols(root, List.of("was"), new DeclaredTypes(new NoCache(), "development"))
                .text("Ledger"));
  }

  @Test
  void whenAnotherMemberOfItsTypeChangesThenOneMemberAnchorsTextStandsStillAndTheOthersMoves()
      throws IOException {
    Files.createDirectories(root.resolve("was/demo"));
    Files.createDirectories(root.resolve("is/demo"));
    Files.writeString(
        root.resolve("was/demo/Ledger.java"),
        """
        package demo;

        final class Ledger {
          int post(int cents) { return cents; }

          int refund(int cents) { return -cents; }
        }
        """);
    Files.writeString(
        root.resolve("is/demo/Ledger.java"),
        """
        package demo;

        final class Ledger {
          int post(int cents) { return cents; }

          int refund(int cents) { return Math.negateExact(cents); }
        }
        """);
    JavaSymbols was =
        new JavaSymbols(root, List.of("was"), new DeclaredTypes(new NoCache(), "development"));
    JavaSymbols is =
        new JavaSymbols(root, List.of("is"), new DeclaredTypes(new NoCache(), "development"));

    assertThat(is.text("Ledger#post")).isPresent().isEqualTo(was.text("Ledger#post"));
    assertThat(is.text("Ledger#refund")).isPresent().isNotEqualTo(was.text("Ledger#refund"));
  }

  @Test
  void memberAnchorIsDeclaredAtTheLinesOfItsFirstMemberOfThatNameAndAnUnknownMemberIsNot()
      throws IOException {
    Files.createDirectories(root.resolve("src/demo"));
    Files.writeString(
        root.resolve("src/demo/Pay.java"),
        """
        package demo;

        final class Pay {
          private int a, total;

          int post(int cents) {
            return cents;
          }

          int post() { return 0; }

          enum Kind { CARD, CASH }

          record Receipt(int cents) {}
        }
        """);
    JavaSymbols symbols =
        new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development"));

    assertThat(
            List.of("Pay#total", "Pay#post", "Kind#CASH", "Receipt#cents", "Pay#gone", "Gone#post"))
        .map(symbols::declaration)
        .containsExactly(
            Optional.of(new Span("src/demo/Pay.java", 4, 4)),
            Optional.of(new Span("src/demo/Pay.java", 6, 8)),
            Optional.of(new Span("src/demo/Pay.java", 12, 12)),
            Optional.of(new Span("src/demo/Pay.java", 14, 14)),
            Optional.empty(),
            Optional.empty());
  }

  @ParameterizedTest
  @CsvSource({
    "LinksGate, true",
    "Gate, true",
    "Ledger#post, true",
    "Ledger#, false",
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

  @Nested
  class Members {

    @TempDir private Path root;

    @Test
    void textOfAnUnknownMemberOfOneKnownTypeIsNone() throws IOException {
      Files.createDirectories(root.resolve("src/demo"));
      Files.writeString(
          root.resolve("src/demo/Pay.java"), "final class Pay { int post() { return 0; } }\n");
      JavaSymbols symbols =
          new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development"));

      assertThat(symbols.text("Pay#gone")).isEmpty();
    }

    @Test
    void twoTypesOnOneLineEachHaveTheirOwnText() throws IOException {
      Files.createDirectories(root.resolve("src/demo"));
      Files.writeString(
          root.resolve("src/demo/Two.java"),
          "final class First { int a() { return 1; } }"
              + " final class Second { int b() { return 2; } }\n");
      JavaSymbols symbols =
          new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development"));

      assertThat(symbols.text("Second"))
          .hasValueSatisfying(text -> assertThat(text).contains("b()").doesNotContain("a()"));
    }

    @Test
    void textOfOneRecordComponentOrAnEnumConstantIsThatMemberAlone() throws IOException {
      Files.createDirectories(root.resolve("src/demo"));
      Files.writeString(
          root.resolve("src/demo/Pay.java"),
          """
          package demo;

          final class Pay {
            enum Kind { CARD, CASH }

            record Receipt(int cents, String note) {}
          }
          """);
      JavaSymbols symbols =
          new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development"));

      assertThat(List.of("Receipt#cents", "Kind#CASH", "Kind"))
          .map(symbols::text)
          .containsExactly(
              Optional.of("int cents"),
              Optional.of("CASH"),
              Optional.of("enum Kind {\n}\nCARD\nCASH"));
    }

    @Test
    void typeTheParserNoLongerFindsInItsFileIsHeldAsItsStoredLines() throws IOException {
      Files.createDirectories(root.resolve("src/demo"));
      Files.writeString(
          root.resolve("src/demo/Gate.java"),
          "package demo;\nfinal class Gate {}\nclass B {}\nend\n");
      FakeCache cache = new FakeCache();
      new JavaSymbols(root, List.of("src"), new DeclaredTypes(cache, "development"))
          .declaration("Gate");
      cache.write(cache.keys().getFirst(), "Ghost\t2\t3\nBeyond\t3\t9\n");
      JavaSymbols symbols =
          new JavaSymbols(root, List.of("src"), new DeclaredTypes(cache, "development"));

      assertThat(List.of("Ghost", "Beyond"))
          .map(symbols::text)
          .containsExactly(
              Optional.of("final class Gate {}\nclass B {}"), Optional.of("class B {}\nend"));
    }
  }
}
