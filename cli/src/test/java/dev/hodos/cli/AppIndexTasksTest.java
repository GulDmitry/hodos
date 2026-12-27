package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Answer;
import dev.hodos.core.page.Continuation;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppIndexTasksTest {

  @TempDir private Path folder;

  @Test
  void taskAskedForAnIdTheAppIndexHoldsNoCardForIsRefusedNamingIt() throws IOException {
    Files.createDirectories(folder.resolve("cards"));
    Files.writeString(folder.resolve("cards/shop-requirement-a.md"), "# A\n");

    Answer answer =
        new AppIndexTasks(() -> folder, 1000)
            .task(List.of("shop#requirement:a", "shop#requirement:gone"), Optional.empty());

    assertThat(answer.refusal())
        .hasValue("the app index holds no card `shop#requirement:gone`; `tasks` lists them");
  }

  @Test
  void tasksContinuedAfterTheTaskLinesChangedIsRefusedAskingAgainWithoutIt() throws IOException {
    Files.writeString(folder.resolve("app-index.md"), "shop#requirement:b · B · read\n");
    String earlier = new Continuation("tasks", List.of(), 10, "1f2e3d").id();

    Answer answer = new AppIndexTasks(() -> folder, 1000).tasks(Optional.of(earlier));

    assertThat(answer.refusal())
        .hasValueSatisfying(reason -> assertThat(reason).endsWith("ask again without it"));
  }

  @Test
  void cardPastTheCapIsServedCutWithOneContinuationThatReadsTheRest() throws IOException {
    Files.createDirectories(folder.resolve("cards"));
    String card = "# A\n" + "step one of the card\n".repeat(40);
    Files.writeString(folder.resolve("cards/shop-requirement-a.md"), card);
    AppIndexTasks tasks = new AppIndexTasks(() -> folder, 60);
    List<String> ids = List.of("shop#requirement:a");

    String first = tasks.task(ids, Optional.empty()).text();
    String id = first.substring(first.lastIndexOf("continuation: ") + 14).strip();
    String second = tasks.task(ids, Optional.of(id)).text();

    assertThat(first)
        .startsWith("# A\n")
        .contains("\ncontinuation: ")
        .hasSizeLessThan(card.length());
    assertThat(second).doesNotStartWith("# A\n");
    assertThat(card).contains(second.lines().findFirst().orElse("?"));
  }
}
