package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ConfigurationAssemblyTest {

  @TempDir private Path root;

  @Test
  void sourcesOfAnOrganizationHoldTheCodeOfItsMountsSoOneCachedRunNeverOutlivesAnEdit()
      throws IOException {
    Files.writeString(
        root.resolve("hodos.yml"), "org:\n  mounts: {api: {path: code/api, module: Shop/Api}}\n");
    Files.createDirectories(root.resolve("code/api"));
    Files.writeString(root.resolve("code/api/A.java"), "class A {}\n");
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    var configuration = assembly.configuration(root);
    var files = assembly.tree(root, assembly.reader(root, configuration));

    assertThat(
            assembly
                .sources(
                    root,
                    configuration,
                    files,
                    assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()))
                .keySet())
        .contains("api/A.java");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "layers: {scip: ['index.scip']}|index.scip",
        "layers: {scip: ['*.scip']}|a.scip",
        "{}|app-index/app-index.json",
        "app-index: {path: cards}|cards/app-index.json"
      })
  void aChangedScipIndexOrStoredAppIndexChangesTheSourcesSoTheCachedGateReruns(
      String configuration, String file) throws IOException {
    Files.writeString(root.resolve("hodos.yml"), configuration + "\n");
    Files.createDirectories(root.resolve(file).getParent());
    Files.write(root.resolve(file), new byte[] {1});
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    var read = assembly.configuration(root);
    var files = assembly.tree(root, assembly.reader(root, read));
    var symbols = assembly.symbols(root, read, CacheAssembly.off().declaredTypes());
    var before = assembly.sources(root, read, files, symbols);
    Files.write(root.resolve(file), new byte[] {2});

    assertThat(assembly.sources(root, read, files, symbols)).isNotEqualTo(before);
  }
}
