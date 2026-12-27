package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Answer;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CatalogTest {

  @Test
  void taskWithSixIdsIsRefusedNamingTheLimitOfFive() {
    Catalog catalog =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.empty(), Optional.of(new FakeTasking())));

    Optional<Answer> answer = catalog.call("task", Map.of("id", Collections.nCopies(6, "a")));

    assertThat(answer)
        .get()
        .extracting(Answer::refusal)
        .isEqualTo(Optional.of("`task` takes at most 5 of `id`, not 6"));
  }

  @Test
  void cutTasksAnswerNamesTheNarrowerCallAndAnEmptyOneSaysSoAndNamesTheNextTool() {
    Catalog cut =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(
                Optional.empty(),
                Optional.of(
                    new FakeTextTasking(
                        "shop#requirement:a · A · read\ncontinuation: tasks~1\n"))));
    Catalog empty =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.empty(), Optional.of(new FakeTextTasking(""))));

    assertThat(cut.call("tasks", Map.of()))
        .get()
        .extracting(Answer::text)
        .asString()
        .contains("Cut at the cap: call `tasks` with `continue`")
        .contains("`task` with the ids of the lines read");
    assertThat(empty.call("tasks", Map.of()))
        .get()
        .extracting(Answer::text)
        .asString()
        .contains("holds no task lines")
        .contains("`search`");
  }

  @Test
  void cutTaskAnswerNamesTheNarrowerCallAndAnEmptyOneNamesTasks() {
    Catalog cut =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(
                Optional.empty(), Optional.of(new FakeTextTasking("# A\ncontinuation: task~1\n"))));
    Catalog empty =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.empty(), Optional.of(new FakeTextTasking(""))));

    assertThat(cut.call("task", Map.of("id", List.of("a"))))
        .get()
        .extracting(Answer::text)
        .asString()
        .contains("Cut at the cap: call `task` with `continue`")
        .contains("`task` with fewer ids");
    assertThat(empty.call("task", Map.of("id", List.of("a"))))
        .get()
        .extracting(Answer::text)
        .asString()
        .contains("`tasks`");
  }
}
