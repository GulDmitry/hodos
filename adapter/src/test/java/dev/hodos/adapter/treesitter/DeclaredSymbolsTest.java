package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.Diagnostic;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DeclaredSymbolsTest {

  @Test
  void phpClassRequirementNamesIsFound(@TempDir Path root) throws IOException {
    Files.createDirectories(root.resolve("src"));
    Files.writeString(root.resolve("src/Order.php"), "<?php\nclass OrderService {\n}\n");

    DeclaredSymbols symbols = new DeclaredSymbols(root, List.of("src"), new TreeSitterQueries());

    assertThat(symbols.isSymbol("OrderService")).isTrue();
    assertThat(symbols.declaration("OrderService"))
        .hasValueSatisfying(span -> assertThat(span.file()).isEqualTo("src/Order.php"));
    assertThat(symbols.text("OrderService")).contains("class OrderService {\n}");
  }

  @Test
  void typescriptClassRequirementNamesIsFound(@TempDir Path root) throws IOException {
    Files.createDirectories(root.resolve("web"));
    Files.writeString(
        root.resolve("web/order.ts"), "export class OrderView {}\nexport interface OrderRow {}\n");

    DeclaredSymbols symbols = new DeclaredSymbols(root, List.of("web"), new TreeSitterQueries());

    assertThat(symbols.declaration("OrderView")).isPresent();
    assertThat(symbols.declaration("OrderRow"))
        .hasValueSatisfying(span -> assertThat(span.firstLine()).isEqualTo(2));
    assertThat(symbols.declaration("Ghost")).isEmpty();
  }

  @Test
  void phpFileThatDoesNotParseIsNamedAsUnparsed(@TempDir Path root) throws IOException {
    Files.createDirectories(root.resolve("src"));
    Files.writeString(root.resolve("src/Bad.php"), "<?php\nclass { {\n");

    DeclaredSymbols symbols = new DeclaredSymbols(root, List.of("src"), new TreeSitterQueries());

    assertThat(symbols.unparsed())
        .extracting(Diagnostic::code, Diagnostic::subject)
        .containsExactly(tuple("unparsed-source", "src/Bad.php"));
  }

  @Test
  void sourceRootExistsOnlyWhenOneConfiguredFolderIsDirectory(@TempDir Path root)
      throws IOException {
    Files.createDirectories(root.resolve("src"));
    Files.writeString(root.resolve("file"), "x");

    assertThat(
            new DeclaredSymbols(root, List.of("gone", "src"), new TreeSitterQueries())
                .hasSourceRoot())
        .isTrue();
    assertThat(
            new DeclaredSymbols(root, List.of("gone", "file"), new TreeSitterQueries())
                .hasSourceRoot())
        .isFalse();
    assertThat(new DeclaredSymbols(root, List.of(), new TreeSitterQueries()).hasSourceRoot())
        .isFalse();
  }

  @Test
  void wordIsSymbolOnlyWhenCapitalisedMixedCase(@TempDir Path root) {
    DeclaredSymbols symbols = new DeclaredSymbols(root, List.of(), new TreeSitterQueries());

    assertThat(symbols.isSymbol("OrderService")).isTrue();
    assertThat(symbols.isSymbol("orderService")).isFalse();
    assertThat(symbols.isSymbol("ORDER")).isFalse();
    assertThat(symbols.isSymbol("order")).isFalse();
  }

  @Test
  void onlyPhpAndTypescriptFilesAreReadAndFolderNamedLikeOneIsSkipped(@TempDir Path root)
      throws IOException {
    Files.createDirectories(root.resolve("src/folder.php"));
    Files.writeString(root.resolve("src/notes.txt"), "class NotesText {}");
    Files.writeString(root.resolve("src/types.d.ts"), "export class Declared {}");
    Files.writeString(root.resolve("src/Order.php"), "<?php\nclass OrderService {\n}\n");

    DeclaredSymbols symbols = new DeclaredSymbols(root, List.of("src"), new TreeSitterQueries());

    assertThat(symbols.texts()).containsOnlyKeys("src/Order.php");
  }

  @Test
  void globMatchesWhenFileOfTheTreeFitsIt(@TempDir Path root) throws IOException {
    Files.createDirectories(root.resolve("src"));
    Files.writeString(root.resolve("src/Order.php"), "<?php\n");
    DeclaredSymbols symbols = new DeclaredSymbols(root, List.of("src"), new TreeSitterQueries());

    assertThat(symbols.matches("src/*.php")).isTrue();
    assertThat(symbols.matches("src/*.ts")).isFalse();
  }
}
