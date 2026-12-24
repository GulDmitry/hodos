package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class LeakFixturesTest {

  private final CodeBase codeBase = new CodeBase();
  private final TreeFiles treeFiles = new TreeFiles();

  @Test
  void whenEverySourceFolderIsReadThenEveryLeakTermsFileHoldsOnlyTheInventedTermAcme() {
    List<String> files =
        codeBase.sourceRoots().stream()
            .map(sourceRoot -> sourceRoot.substring(0, sourceRoot.indexOf("/src/") + 4))
            .distinct()
            .flatMap(sources -> treeFiles.under(sources).stream())
            .filter(file -> file.substring(file.lastIndexOf('/') + 1).startsWith("leak-terms"))
            .toList();

    assertThat(files).isNotEmpty();
    assertThat(files)
        .allSatisfy(file ->
            assertThat(codeBase.text(file).lines())
                .as(file)
                .allMatch(line -> line.isBlank() || line.startsWith("#") || "ACME".equals(line)));
  }
}
