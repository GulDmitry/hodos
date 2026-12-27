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

  @Test
  void tasksAndTaskPassNoContinuationWhenNoneIsGivenAndTheGivenOneWhenItIs() {
    Catalog catalog =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.empty(), Optional.of(new FakeContinuedTasking())));

    assertThat(catalog.call("tasks", Map.of()).get().text()).contains("tasks Optional.empty");
    assertThat(catalog.call("tasks", Map.of("continue", "tasks~1")).get().text())
        .contains("tasks Optional[tasks~1]");
    assertThat(catalog.call("task", Map.of("id", List.of("a"))).get().text())
        .contains("task Optional.empty");
    assertThat(catalog.call("task", Map.of("id", List.of("a"), "continue", "task~1")).get().text())
        .contains("task Optional[task~1]");
  }

  @Test
  void taskWithFiveIdsIsAnsweredNotRefused() {
    Catalog catalog =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.empty(), Optional.of(new FakeTasking())));

    Optional<Answer> answer = catalog.call("task", Map.of("id", Collections.nCopies(5, "a")));

    assertThat(answer.get().refusal()).isEmpty();
    assertThat(answer.get().text()).contains("cards a,a,a,a,a");
  }

  @Test
  void checkOfScopeInsideTheTreeIsJudgedAndEmptyJudgmentSaysNoFinding() {
    Catalog found =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(
                Optional.of(scope -> Answer.of("finding in " + scope + "\n")), Optional.empty()));
    Catalog none =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.of(_ -> Answer.of("")), Optional.empty()));

    assertThat(found.call("check", Map.of("scope", "docs/a.md")).get().text())
        .contains("finding in docs/a.md");
    assertThat(found.call("check", Map.of("scope", "docs/../b.md")).get().refusal()).isEmpty();
    assertThat(found.call("check", Map.of("scope", "bad\0path")).get().text())
        .contains("finding in bad");
    assertThat(none.call("check", Map.of("scope", ".")).get().text()).isEqualTo("No finding.\n");
  }

  @Test
  void checkOfScopeAboveTheTreeOrAbsoluteIsRefusedAndNotJudged() {
    Catalog catalog =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.of(_ -> Answer.of("judged")), Optional.empty()));

    assertThat(catalog.call("check", Map.of("scope", "../x")).get().refusal())
        .contains("`../x` leaves the tree");
    assertThat(catalog.call("check", Map.of("scope", "/etc")).get().refusal())
        .contains("`/etc` leaves the tree");
  }

  @Test
  void checkKeepsRefusalOfTheJudgeAsIs() {
    Catalog catalog =
        new Catalog(
            (_, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.of(_ -> Answer.refused("no gates")), Optional.empty()));

    assertThat(catalog.call("check", Map.of("scope", ".")).get().refusal()).contains("no gates");
  }
}
