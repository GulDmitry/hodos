package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.Card;
import dev.hodos.core.index.Answer;
import dev.hodos.core.page.Continuation;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppIndexTasksTest {

  @TempDir private Path folder;

  @Test
  void taskAskedForAnIdTheAppIndexHoldsNoCardForIsRefusedNamingIt() throws IOException {
    new AppIndexFolder(folder).write(new AppIndex(List.of(card("shop#requirement:a", 0))));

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
    new AppIndexFolder(folder).write(new AppIndex(List.of(card("shop#requirement:a", 40))));
    String card = Files.readString(folder.resolve("cards/shop-requirement-a.md"));
    AppIndexTasks tasks = new AppIndexTasks(() -> folder, 60);
    List<String> ids = List.of("shop#requirement:a");

    String first = tasks.task(ids, Optional.empty()).text();
    String id = first.substring(first.lastIndexOf("continuation: ") + 14).strip();
    String second = tasks.task(ids, Optional.of(id)).text();

    assertThat(first).startsWith("# A").contains("\ncontinuation: ").hasSizeLessThan(card.length());
    assertThat(second).doesNotStartWith("# A");
    assertThat(card).contains(second.lines().findFirst().orElse("?"));
  }

  @Test
  void taskAskedForAnIdThatOnlySanitizesToTheFileOfOneCardIsRefusedNamingIt() {
    new AppIndexFolder(folder).write(new AppIndex(List.of(card("shop#requirement:a", 0))));

    Answer answer =
        new AppIndexTasks(() -> folder, 1000).task(List.of("shop requirement a"), Optional.empty());

    assertThat(answer.refusal())
        .hasValue("the app index holds no card `shop requirement a`; `tasks` lists them");
  }

  @Test
  void taskLinesPastTheCapAreCutAndOneContinuationReadsTheRest() throws IOException {
    String lines =
        IntStream.range(0, 40)
            .mapToObj(each -> "shop#requirement:r" + each + " · R · read\n")
            .collect(Collectors.joining());
    Files.writeString(folder.resolve("app-index.md"), lines);
    AppIndexTasks tasks = new AppIndexTasks(() -> folder, 60);

    String first = tasks.tasks(Optional.empty()).text();
    String id = first.substring(first.lastIndexOf("continuation: ") + 14).strip();
    String second = tasks.tasks(Optional.of(id)).text();

    assertThat(first).contains("\ncontinuation: ").hasSizeLessThan(lines.length());
    assertThat(second).isNotEmpty().hasSizeLessThan(lines.length());
    assertThat(second).doesNotStartWith("shop#requirement:r0 ");
    assertThat(lines).contains(second.lines().findFirst().orElse("?"));
  }

  private static Card card(String id, int preconditions) {
    return new Card(
        id,
        "A",
        Stream.generate(() -> "the cart holds an item").limit(preconditions).toList(),
        List.of(),
        List.of());
  }
}
