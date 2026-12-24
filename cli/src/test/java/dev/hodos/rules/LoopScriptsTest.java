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
  void whenLoopFilesAreReadThenEachFirstLineIsTheHodosMarkerAndNoLineTheHarnessMarker() {
    List<String> files = treeFiles.under("loop");

    assertThat(files).isNotEmpty();
    assertThat(files)
        .allSatisfy(file -> {
          List<String> lines = codeBase.text(file).lines().toList();
          assertThat(lines).as(file).first().isEqualTo("# hodos harness");
          assertThat(lines).as(file).doesNotContain("# harness");
        });
  }
}
