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
  void phpClassARequirementNamesIsFound(@TempDir Path root) throws IOException {
    Files.createDirectories(root.resolve("src"));
    Files.writeString(root.resolve("src/Order.php"), "<?php\nclass OrderService {\n}\n");

    DeclaredSymbols symbols = new DeclaredSymbols(root, List.of("src"), new TreeSitterQueries());

    assertThat(symbols.isSymbol("OrderService")).isTrue();
    assertThat(symbols.declaration("OrderService"))
        .hasValueSatisfying(span -> assertThat(span.file()).isEqualTo("src/Order.php"));
    assertThat(symbols.text("OrderService")).contains("class OrderService {\n}");
  }

  @Test
  void typescriptClassARequirementNamesIsFound(@TempDir Path root) throws IOException {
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
}
