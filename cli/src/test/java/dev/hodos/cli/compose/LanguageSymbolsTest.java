package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.java.DeclaredTypes;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.treesitter.DeclaredSymbols;
import dev.hodos.adapter.treesitter.TreeSitterQueries;
import dev.hodos.core.cache.NoCache;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LanguageSymbolsTest {

  @Test
  void classOfAnotherLanguageIsFoundBesideJavaOnes(@TempDir Path root) throws IOException {
    Files.createDirectories(root.resolve("src"));
    Files.writeString(root.resolve("src/OrderView.ts"), "export class OrderView {}\n");
    LanguageSymbols symbols =
        new LanguageSymbols(
            new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development")),
            new DeclaredSymbols(root, List.of("src"), new TreeSitterQueries()));

    assertThat(symbols.declaration("OrderView")).isPresent();
    assertThat(symbols.text("OrderView")).contains("export class OrderView {}");
  }

  @Test
  void wordDeclaredInNoMountIsReportedOnce(@TempDir Path root) throws IOException {
    Files.createDirectories(root.resolve("src"));
    LanguageSymbols symbols =
        new LanguageSymbols(
            new JavaSymbols(root, List.of("src"), new DeclaredTypes(new NoCache(), "development")),
            new DeclaredSymbols(root, List.of("src"), new TreeSitterQueries()));

    assertThat(symbols.isSymbol("GhostService")).isTrue();
    assertThat(symbols.declaration("GhostService")).isEmpty();
    assertThat(symbols.text("GhostService")).isEmpty();
  }
}
