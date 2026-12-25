package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class LoopScriptsTest {

  private final CodeBase codeBase;
  private final TreeFiles treeFiles = new TreeFiles();

  LoopScriptsTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void whenAScriptUnderLoopBinIsReadThenItsMarkerLineIsHodosHarnessAndNoLineIsHarness() {
    List<String> scripts = treeFiles.under("harness/bin");

    assertThat(scripts)
        .isNotEmpty()
        .allSatisfy(script -> {
          List<String> lines = codeBase.text(script).lines().toList();
          assertThat(lines.stream().dropWhile(line -> line.startsWith("#!")).findFirst())
              .as(script)
              .contains("# hodos harness");
          assertThat(lines).as(script).doesNotContain("# harness");
        });
  }
}
