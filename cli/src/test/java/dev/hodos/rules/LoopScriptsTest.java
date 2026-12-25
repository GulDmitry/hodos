package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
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
    List<String> scripts =
        Stream.concat(treeFiles.under("loop/bin").stream(), Stream.of("loop/profile")).toList();

    assertThat(treeFiles.under("loop/bin")).isNotEmpty();
    assertThat(scripts)
        .allSatisfy(script -> {
          List<String> lines = codeBase.text(script).lines().toList();
          assertThat(lines.stream().dropWhile(line -> line.startsWith("#!")).findFirst())
              .as(script)
              .contains("# hodos harness");
          assertThat(lines).as(script).doesNotContain("# harness");
        });
  }
}
