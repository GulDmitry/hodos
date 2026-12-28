package dev.hodos.adapter.model;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.Turn;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AnswerFolderTest {

  @Test
  void anAnswerWrittenUnderOneKeyComesBackWithItsToolCallsAndEveryTokenFigure(@TempDir Path root) {
    Turn turn =
        new Turn(
            "abc-1", List.of(new ToolCall("c1", "open", Map.of("id", "abc-2"))), 120, 7, 30, 40);
    new AnswerFolder(root.resolve("answers")).write("k", turn);

    assertThat(new AnswerFolder(root.resolve("answers")).read("k")).contains(turn);
  }

  @Test
  void aKeyNothingWasWrittenUnderReadsNothingAndTheFolderIsIgnoredByGit(@TempDir Path root)
      throws IOException {
    AnswerFolder answers = new AnswerFolder(root.resolve("answers"));
    answers.write("k", new Turn("abc-1", List.of(), 1, 1));

    assertThat(answers.read("other")).isEmpty();
    assertThat(Files.readString(root.resolve("answers/.gitignore"))).isEqualTo("*\n");
  }

  @Test
  void anEntryThatIsNoJsonReadsNothingInsteadOfFailingTheRun(@TempDir Path root)
      throws IOException {
    AnswerFolder answers = new AnswerFolder(root.resolve("answers"));
    answers.write("k", new Turn("abc-1", List.of(), 1, 1));
    try (var files = Files.list(root.resolve("answers"))) {
      Path entry =
          files.filter(file -> file.toString().endsWith(".json")).findFirst().orElseThrow();
      Files.writeString(entry, "{ cut");
    }

    assertThat(answers.read("k")).isEmpty();
  }
}
