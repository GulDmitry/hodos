package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.wiring.TestLoopBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoopPromptTest {

  @TempDir private Path repository;

  @Test
  void whenTodoStartsThenPromptMdHoldsTheTodoAndHandoffText() throws Exception {
    Files.createDirectories(repository.resolve("harness/prompts"));
    Files.writeString(repository.resolve("harness/prompts/todo.md"), "walk the board\n");
    Files.writeString(repository.resolve("harness/prompts/handoff.md"), "hand off when grown\n");

    Path prompt = new LoopPrompt(new TestLoopBuilder(repository).build().context()).write("todo");

    assertThat(prompt).hasContent("walk the board\n\nhand off when grown\n");
  }

  @Test
  void
      whenOneSessionOpensWithOnePendingMessageThenTheFirstPromptCarriesItOnceAndThePendingFileGoes()
          throws Exception {
    Files.createDirectories(repository.resolve("local/loop"));
    Files.writeString(repository.resolve("local/loop/pending"), "fix the tick");
    LoopPrompt prompt = new LoopPrompt(new TestLoopBuilder(repository).build().context());

    String first = prompt.first("todo");
    String second = prompt.first("todo");

    assertThat(first).startsWith("/loop Read ").endsWith("before any other work): fix the tick");
    assertThat(second).doesNotContain("fix the tick");
    assertThat(repository.resolve("local/loop/pending")).doesNotExist();
  }
}
